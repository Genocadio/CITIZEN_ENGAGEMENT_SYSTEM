package com.genoyves.ces.service;

import com.genoyves.ces.dto.request.IssueRequestDto;
import com.genoyves.ces.dto.request.LinkIssueRequestDto;
import com.genoyves.ces.dto.response.IssueResponseDto;
import com.genoyves.ces.entity.Issue;
import com.genoyves.ces.entity.Location;
import com.genoyves.ces.enums.IssueType;
import com.genoyves.ces.enums.PostType;
import com.genoyves.ces.mapper.IssueMapper;
import com.genoyves.ces.repository.AttachmentRepository;
import com.genoyves.ces.repository.IssueRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.genoyves.ces.enums.LinkType;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class IssueService {

    private final IssueRepository issueRepository;
    private final AttachmentRepository attachmentRepository;
    private final LocationService locationService;
    private final IssueMapper issueMapper;

    private String generateTicketId() {
        return "TKT-" + System.currentTimeMillis() + "-" + (int)(Math.random() * 1000);
    }

    public IssueResponseDto createIssue(IssueRequestDto requestDto, Long currentUserId) {
        Issue issue = issueMapper.toEntity(requestDto);

        if (issue.getIssueType() == IssueType.NEGATIVE_ISSUE) {
            issue.setTicketId(generateTicketId());
        }

        // Handle location using LocationService
        if (issue.getLocation() != null) {
            Location location = locationService.findOrCreateLocation(issue.getLocation());
            issue.setLocation(location);
        }

        Issue savedIssue = issueRepository.save(issue);

        // Handle attachments after saving issue (to get the ID)
        if (requestDto.getAttachments() != null && !requestDto.getAttachments().isEmpty()) {
            final Issue finalSavedIssue = savedIssue;
            savedIssue.getAttachments().forEach(attachment -> {
                attachment.setParentId(finalSavedIssue.getId());
                attachment.setParentType(PostType.ISSUE);
            });
            savedIssue = issueRepository.save(savedIssue);
        }

        return issueMapper.toResponseDto(savedIssue, currentUserId);
    }

    public IssueResponseDto linkIssue(Long issueId, LinkIssueRequestDto linkRequest, Long currentUserId) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found with id: " + issueId));

        Issue linkedIssue = issueRepository.findById(linkRequest.getLinkedIssueId())
                .orElseThrow(() -> new RuntimeException("Linked issue not found with id: " + linkRequest.getLinkedIssueId()));

        // Handle parent-child relationships
        if (linkRequest.getLinkType() == LinkType.PARENT_OF) {
            linkedIssue.setParentIssue(issue);
            issue.getChildIssues().add(linkedIssue);
        } else if (linkRequest.getLinkType() == LinkType.CHILD_OF) {
            issue.setParentIssue(linkedIssue);
            linkedIssue.getChildIssues().add(issue);
        } else {
            // Handle regular linked issues
            issue.getLinkedIssues().add(linkedIssue);
            linkedIssue.getLinkedIssues().add(issue);
        }

        issueRepository.save(issue);
        issueRepository.save(linkedIssue);

        return issueMapper.toResponseDto(issue, currentUserId);
    }

    public IssueResponseDto unlinkIssue(Long issueId, Long linkedIssueId, Long currentUserId) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new RuntimeException("Issue not found with id: " + issueId));

        Issue linkedIssue = issueRepository.findById(linkedIssueId)
                .orElseThrow(() -> new RuntimeException("Linked issue not found with id: " + linkedIssueId));

        // Remove all types of links
        issue.getLinkedIssues().remove(linkedIssue);
        linkedIssue.getLinkedIssues().remove(issue);

        issue.getChildIssues().remove(linkedIssue);
        linkedIssue.getChildIssues().remove(issue);

        if (linkedIssue.getParentIssue() != null && linkedIssue.getParentIssue().equals(issue)) {
            linkedIssue.setParentIssue(null);
        }
        if (issue.getParentIssue() != null && issue.getParentIssue().equals(linkedIssue)) {
            issue.setParentIssue(null);
        }

        issueRepository.save(issue);
        issueRepository.save(linkedIssue);

        return issueMapper.toResponseDto(issue, currentUserId);
    }

    public IssueResponseDto updateIssue(Long id, IssueRequestDto requestDto, Long currentUserId) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Issue not found with id: " + id));

        // Delete existing attachments
        attachmentRepository.deleteByParentIdAndParentType(id, PostType.ISSUE);

        issueMapper.updateEntity(issue, requestDto);

        // Handle location using LocationService
        if (issue.getLocation() != null) {
            Location location = locationService.findOrCreateLocation(issue.getLocation());
            issue.setLocation(location);
        }

        Issue updatedIssue = issueRepository.save(issue);

        // Set parent references for new attachments
        if (updatedIssue.getAttachments() != null) {
            final Issue finalUpdatedIssue = updatedIssue;
            updatedIssue.getAttachments().forEach(attachment -> {
                attachment.setParentId(finalUpdatedIssue.getId());
                attachment.setParentType(PostType.ISSUE);
            });
            updatedIssue = issueRepository.save(updatedIssue);
        }

        return issueMapper.toResponseDto(updatedIssue, currentUserId);
    }

    public void deleteIssue(Long id) {
        if (!issueRepository.existsById(id)) {
            throw new RuntimeException("Issue not found with id: " + id);
        }
        // Attachments will be deleted by cascade
        issueRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public IssueResponseDto getIssueById(Long id, Long currentUserId) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Issue not found with id: " + id));
        return issueMapper.toResponseDto(issue, currentUserId);
    }

    @Transactional(readOnly = true)
    public List<IssueResponseDto> getAllIssues(Long currentUserId) {
        List<Issue> issues = issueRepository.findAll();
        return issues.stream()
                .map(issue -> issueMapper.toResponseDto(issue, currentUserId))
                .toList();
    }
}