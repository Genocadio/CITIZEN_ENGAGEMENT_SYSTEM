package com.genoyves.ces.service;

import com.genoyves.ces.dto.request.IssueRequestDto;
import com.genoyves.ces.dto.request.LinkIssueRequestDto;
import com.genoyves.ces.dto.response.IssueResponseDto;
import com.genoyves.ces.entity.Issue;
import com.genoyves.ces.entity.Location;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.*;
import com.genoyves.ces.exception.ResourceNotFoundException;
import com.genoyves.ces.mapper.IssueMapper;
import com.genoyves.ces.repository.AttachmentRepository;
import com.genoyves.ces.repository.IssueRepository;
import com.genoyves.ces.repository.UserRepository;
import com.genoyves.ces.service.EmailService;
import com.genoyves.ces.enums.EmailStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class IssueService {

    private final IssueRepository issueRepository;
    private final AttachmentRepository attachmentRepository;
    private final LocationService locationService;
    private final IssueMapper issueMapper;
    private final UserRepository userRepository;
    private final EmailService emailService;

    private String generateTicketId() {
        int randomNumber = (int) (Math.random() * 90000) + 10000; // Generates a 5-digit number
        return "TK" + randomNumber;
    }


    @Transactional(readOnly = true)
    public Page<IssueResponseDto> searchIssues(String query, Long currentUserId, Pageable pageable) {
        Page<Issue> issues = issueRepository.searchIssues(query, pageable);
        return issues.map(issue -> issueMapper.toResponseDto(issue, currentUserId));
    }

    public IssueResponseDto updateIssueStatus(Long issueId, IssueStatus status, Long currentUserId) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue", "id", issueId));
        issue.setIssueStatus(status);
        Issue savedIssue = issueRepository.save(issue);
        
        // Send email notification to issue creator about status change (async)
        if (savedIssue.getCreatedBy() != null) {
            emailService.sendIssueStatusUpdateEmail(savedIssue, savedIssue.getCreatedBy(), status)
                    .thenAccept(result -> {
                        if (result != null && result.getStatus() == EmailStatus.FAILED) {
                            log.warn("Failed to send status update email to user {}: {}", savedIssue.getCreatedBy().getId(), result.getMessage());
                        }
                    })
                    .exceptionally(throwable -> {
                        log.error("Error sending status update email to user {}: {}", savedIssue.getCreatedBy().getId(), throwable.getMessage());
                        return null;
                    });
        }
        
        return issueMapper.toResponseDto(savedIssue, currentUserId);
    }

    public IssueResponseDto createIssue(IssueRequestDto requestDto, Long currentUserId) {
        Issue issue = issueMapper.toEntity(requestDto);

        // Fix: Check if assignedTo is not null AND has an ID before proceeding
        if(issue.getAssignedTo() != null && issue.getAssignedTo().getId() != null) {
            User leader = userRepository.findById(issue.getAssignedTo().getId()).orElse(null);
            issue.setAssignedTo(leader);
        }

        if (issue.getIssueType() == IssueType.NEGATIVE_ISSUE) {
            issue.setTicketId(generateTicketId());
        }

        // Handle location using LocationService
        if (issue.getLocation() != null) {
            Location location = locationService.findOrCreateLocation(issue.getLocation());
            issue.setLocation(location);
        }
        issue.setUrgency(Urgency.MEDIUM);
        issue.setLevel(Level.CELL);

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

        // Send email notification to issue creator (async)
        User creator = userRepository.findById(currentUserId)
                .orElse(null);
        if (creator != null) {
            emailService.sendIssueCreationEmail(savedIssue, creator)
                    .thenAccept(result -> {
                        if (result != null && result.getStatus() == EmailStatus.FAILED) {
                            log.warn("Failed to send issue creation email to user {}: {}", creator.getId(), result.getMessage());
                        }
                    })
                    .exceptionally(throwable -> {
                        log.error("Error sending issue creation email to user {}: {}", creator.getId(), throwable.getMessage());
                        return null;
                    });
        }

        return issueMapper.toResponseDto(savedIssue, currentUserId);
    }

    public IssueResponseDto toggleFollowIssue(Long issueId, Long currentUserId) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue", "id", issueId));
        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (issue.getFollowers().contains(user)) {
            issue.getFollowers().remove(user);
        } else {
            issue.getFollowers().add(user);
        }
        Issue savedIssue = issueRepository.save(issue);
        return issueMapper.toResponseDto(savedIssue, currentUserId);
    }

    public long getFollowerCount(Long issueId) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue", "id", issueId));
        return issue.getFollowers().size();
    }

    public IssueResponseDto updateUrgency(Long issueId, Urgency urgency, Long currentUserId) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue", "id", issueId));
        issue.updateUrgency(urgency);
        Issue saved = issueRepository.save(issue);
        return issueMapper.toResponseDto(saved, currentUserId);
    }

    public IssueResponseDto escalateLevel(Long issueId, Level newLevel, Long userId, Long currentUserId) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue", "id", issueId));
        issue.escalateLevel(newLevel);
        if (userId != null) {
            User newLeader = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
            issue.setAssignedTo(newLeader);
        }
        Issue saved = issueRepository.save(issue);
        
        // Send email notification to issue creator about escalation (async)
        if (saved.getCreatedBy() != null) {
            emailService.sendIssueStatusUpdateEmail(saved, saved.getCreatedBy(), saved.getIssueStatus())
                    .thenAccept(result -> {
                        if (result != null && result.getStatus() == EmailStatus.FAILED) {
                            log.warn("Failed to send escalation email to user {}: {}", saved.getCreatedBy().getId(), result.getMessage());
                        }
                    })
                    .exceptionally(throwable -> {
                        log.error("Error sending escalation email to user {}: {}", saved.getCreatedBy().getId(), throwable.getMessage());
                        return null;
                    });
        }
        
        return issueMapper.toResponseDto(saved, currentUserId);
    }

    public IssueResponseDto linkIssue(Long issueId, LinkIssueRequestDto linkRequest, Long currentUserId) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue", "id", issueId));

        Issue linkedIssue = issueRepository.findById(linkRequest.getLinkedIssueId())
                .orElseThrow(() -> new ResourceNotFoundException("Issue", "id", linkRequest.getLinkedIssueId()));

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
                .orElseThrow(() -> new ResourceNotFoundException("Issue", "id", issueId));

        Issue linkedIssue = issueRepository.findById(linkedIssueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue", "id", linkedIssueId));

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

    @Transactional(readOnly = true)
    public Page<IssueResponseDto> getAllIssues(Long currentUserId, Pageable pageable) {
        Page<Issue> issues = issueRepository.findAll(pageable);
        return issues.map(issue -> issueMapper.toResponseDto(issue, currentUserId));
    }

    // Add additional paginated methods for specific queries
    @Transactional(readOnly = true)
    public Page<IssueResponseDto> getIssuesByCreatedBy(Long createdById, Long currentUserId, Pageable pageable) {
        Page<Issue> issues = issueRepository.findByCreatedById(createdById, pageable);
        return issues.map(issue -> issueMapper.toResponseDto(issue, currentUserId));
    }

    @Transactional(readOnly = true)
    public Page<IssueResponseDto> getIssuesByAssignedTo(Long assignedToId, Long currentUserId, Pageable pageable) {
        Page<Issue> issues = issueRepository.findByAssignedToId(assignedToId, pageable);
        return issues.map(issue -> issueMapper.toResponseDto(issue, currentUserId));
    }

    @Transactional(readOnly = true)
    public Page<IssueResponseDto> getIssuesByLanguage(Language language, Long currentUserId, Pageable pageable) {
        Page<Issue> issues = issueRepository.findByLanguage(language, pageable);
        return issues.map(issue -> issueMapper.toResponseDto(issue, currentUserId));
    }

    @Transactional(readOnly = true)
    public Page<IssueResponseDto> searchIssuesByKeyword(String keyword, Long currentUserId, Pageable pageable) {
        Page<Issue> issues = issueRepository.findByKeyword(keyword, pageable);
        return issues.map(issue -> issueMapper.toResponseDto(issue, currentUserId));
    }

    public IssueResponseDto updateIssue(Long id, IssueRequestDto requestDto, Long currentUserId) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Issue", "id", id));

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

    // NEW: Like methods
    public IssueResponseDto likeIssue(Long issueId, Long currentUserId) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue", "id", issueId));

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Add user to likes
        issue.getLikes().add(user);

        Issue savedIssue = issueRepository.save(issue);
        return issueMapper.toResponseDto(savedIssue, currentUserId);
    }

    public IssueResponseDto unlikeIssue(Long issueId, Long currentUserId) {
        Issue issue = issueRepository.findById(issueId)
                .orElseThrow(() -> new ResourceNotFoundException("Issue", "id", issueId));

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Remove user from likes
        issue.getLikes().remove(user);

        Issue savedIssue = issueRepository.save(issue);
        return issueMapper.toResponseDto(savedIssue, currentUserId);
    }

    public void deleteIssue(Long id) {
        if (!issueRepository.existsById(id)) {
            throw new ResourceNotFoundException("Issue", "id", id);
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