package com.genoyves.ces.mapper;

import com.genoyves.ces.dto.request.IssueRequestDto;
import com.genoyves.ces.dto.response.IssueResponseDto;
import com.genoyves.ces.entity.Issue;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.PostType;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class IssueMapper {

    private final UserMapper userMapper;
    private final CommentMapper commentMapper;
    private final LocationMapper locationMapper;
    private final AttachmentMapper attachmentMapper;
    private final ResponseMapper responseMapper;

    public Issue toEntity(IssueRequestDto dto) {
        Issue issue = new Issue();
        issue.setTitle(dto.getTitle());
        issue.setDescription(dto.getDescription());
        issue.setLanguage(dto.getLanguage());
        issue.setCategory(dto.getCategory());
        issue.setIsPrivate(dto.getIsPrivate());
        issue.setIssueType(dto.getIssueType());

        if (dto.getCreatedById() != null) {
            User createdBy = new User();
            createdBy.setId(dto.getCreatedById());
            issue.setCreatedBy(createdBy);
        }

        if (dto.getAssignedToId() != null) {
            User assignedTo = new User();
            assignedTo.setId(dto.getAssignedToId());
            issue.setAssignedTo(assignedTo);
        }

        if (dto.getLocation() != null) {
            issue.setLocation(locationMapper.toEntity(dto.getLocation()));
        }

        if (dto.getAttachments() != null && !dto.getAttachments().isEmpty()) {
            issue.setAttachments(dto.getAttachments().stream()
                    .map(attachmentDto -> attachmentMapper.toEntity(attachmentDto, null, PostType.ISSUE))
                    .collect(Collectors.toList()));
        } else {
            issue.setAttachments(new ArrayList<>());
        }

        return issue;
    }

    public void updateEntity(Issue issue, IssueRequestDto dto) {
        issue.setTitle(dto.getTitle());
        issue.setDescription(dto.getDescription());
        issue.setLanguage(dto.getLanguage());
        issue.setCategory(dto.getCategory());
        issue.setIsPrivate(dto.getIsPrivate());
        issue.setIssueType(dto.getIssueType());

        if (dto.getAssignedToId() != null) {
            User assignedTo = new User();
            assignedTo.setId(dto.getAssignedToId());
            issue.setAssignedTo(assignedTo);
        } else {
            issue.setAssignedTo(null);
        }

        if (dto.getLocation() != null) {
            if (issue.getLocation() != null) {
                // Update existing location using basic fields
                issue.getLocation().setDistrict(dto.getLocation().getDistrict());
                issue.getLocation().setSector(dto.getLocation().getSector());
                issue.getLocation().setCell(dto.getLocation().getCell());
                issue.getLocation().setVillage(dto.getLocation().getVillage());

                // Update coordinates if provided
                if (dto.getLocation().getLatitude() != null && dto.getLocation().getLongitude() != null) {
                    issue.getLocation().getCoordinates().clear();
                    issue.getLocation().addCoordinate(dto.getLocation().getLatitude(), dto.getLocation().getLongitude());
                }
            } else {
                issue.setLocation(locationMapper.toEntity(dto.getLocation()));
            }
        } else {
            issue.setLocation(null);
        }

        // Clear existing attachments and add new ones
        issue.getAttachments().clear();
        if (dto.getAttachments() != null && !dto.getAttachments().isEmpty()) {
            issue.getAttachments().addAll(dto.getAttachments().stream()
                    .map(attachmentDto -> attachmentMapper.toEntity(attachmentDto, issue.getId(), PostType.ISSUE))
                    .toList());
        }
    }

    public IssueResponseDto toResponseDto(Issue issue, Long currentUserId) {
        IssueResponseDto dto = new IssueResponseDto();
        dto.setId(issue.getId());
        dto.setTitle(issue.getTitle());
        dto.setDescription(issue.getDescription());
        dto.setLanguage(issue.getLanguage());
        dto.setIssueType(issue.getIssueType());
        dto.setTicketId(issue.getTicketId());
        dto.setCategory(issue.getCategory());
        dto.setPrivate(issue.getIsPrivate());
        dto.setStatus(issue.getIssueStatus());
        dto.setUrgency(issue.getUrgency());
        dto.setCreatedAt(issue.getCreatedAt() != null ? issue.getCreatedAt().toString() : null);
        dto.setUpdatedAt(issue.getUpdatedAt() != null ? issue.getUpdatedAt().toString() : null);

        if (issue.getCreatedBy() != null) {
            dto.setCreatedBy(userMapper.toResponseDto(issue.getCreatedBy()));
        }

        // Fix: Check if assignedTo is not null AND has an ID before proceeding
        if (issue.getAssignedTo() != null && issue.getAssignedTo().getId() != null) {
            dto.setAssignedTo(userMapper.toResponseDto(issue.getAssignedTo()));
            if (issue.getAssignedTo().getRole() != null) {
                dto.setLevel(issue.getAssignedTo().getRole().toString());
            }
        }

        if (issue.getLocation() != null) {
            dto.setLocation(locationMapper.toResponseDto(issue.getLocation()));
        }

        if (issue.getAttachments() != null) {
            dto.setAttachments(issue.getAttachments().stream()
                    .map(attachmentMapper::toResponseDto)
                    .toList());
        }

        if (issue.getResponses() != null) {
            dto.setResponses(issue.getResponses().stream()
                    .map(response -> responseMapper.toResponseDto(response, currentUserId))
                    .toList());
        }

        if (issue.getComments() != null) {
            dto.setComments(issue.getComments().stream()
                    .map(comment -> commentMapper.toResponseDto(comment, currentUserId))
                    .toList());
        }

        // Map parent issue
        if (issue.getParentIssue() != null) {
            dto.setParent(toBasicResponseDto(issue.getParentIssue(), currentUserId));
        }

        // Map linked issues
        if (issue.getLinkedIssues() != null && !issue.getLinkedIssues().isEmpty()) {
            dto.setLinks(issue.getLinkedIssues().stream()
                    .map(linkedIssue -> toBasicResponseDto(linkedIssue, currentUserId))
                    .toList());
        }

        dto.setLikes(issue.getLikes() != null ? issue.getLikes().size() : 0);
        dto.setFollowers(issue.getFollowers() != null ? issue.getFollowers().size() : 0);

        if (currentUserId != null) {
            dto.setLikedByUser(issue.getLikes() != null &&
                    issue.getLikes().stream().anyMatch(user -> user.getId().equals(currentUserId)));
            dto.setFollowedByUser(issue.getFollowers() != null &&
                    issue.getFollowers().stream().anyMatch(user -> user.getId().equals(currentUserId)));
        }

        return dto;
    }

    private IssueResponseDto toBasicResponseDto(Issue issue, Long currentUserId) {
        IssueResponseDto dto = new IssueResponseDto();
        dto.setId(issue.getId());
        dto.setTitle(issue.getTitle());
        dto.setDescription(issue.getDescription());
        dto.setLanguage(issue.getLanguage());
        dto.setCategory(issue.getCategory());
        dto.setPrivate(issue.getIsPrivate());
        dto.setIssueType(issue.getIssueType());
        dto.setTicketId(issue.getTicketId());

        if (issue.getCreatedBy() != null) {
            dto.setCreatedBy(userMapper.toResponseDto(issue.getCreatedBy()));
        }

        if (issue.getAssignedTo() != null) {
            dto.setAssignedTo(userMapper.toResponseDto(issue.getAssignedTo()));
        }

        if (issue.getLocation() != null) {
            dto.setLocation(locationMapper.toResponseDto(issue.getLocation()));
        }

        dto.setLikes(issue.getLikes() != null ? issue.getLikes().size() : 0);
        dto.setFollowers(issue.getFollowers() != null ? issue.getFollowers().size() : 0);

        if (currentUserId != null) {
            dto.setLikedByUser(issue.getLikes() != null &&
                    issue.getLikes().stream().anyMatch(user -> user.getId().equals(currentUserId)));
            dto.setFollowedByUser(issue.getFollowers() != null &&
                    issue.getFollowers().stream().anyMatch(user -> user.getId().equals(currentUserId)));
        }

        return dto;
    }
}