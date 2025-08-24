package com.genoyves.ces.service;

import com.genoyves.ces.dto.request.ResponseRequestDto;
import com.genoyves.ces.dto.response.ResponseResponseDto;
import com.genoyves.ces.entity.Attachment;
import com.genoyves.ces.entity.Issue;
import com.genoyves.ces.entity.Response;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.PostType;
import com.genoyves.ces.mapper.AttachmentMapper;
import com.genoyves.ces.mapper.ResponseMapper;
import com.genoyves.ces.repository.AttachmentRepository;
import com.genoyves.ces.repository.IssueRepository;
import com.genoyves.ces.repository.ResponseRepository;
import com.genoyves.ces.repository.UserRepository;
import com.genoyves.ces.service.EmailService;
import com.genoyves.ces.enums.EmailStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ResponseService {

    private final ResponseRepository responseRepository;
    private final UserRepository userRepository;
    private final IssueRepository issueRepository;
    private final AttachmentRepository attachmentRepository;
    private final ResponseMapper responseMapper;
    private final AttachmentMapper attachmentMapper;
    private final EmailService emailService;

    public ResponseResponseDto createResponse(ResponseRequestDto requestDto, Long responderId) {
        User responder = userRepository.findById(responderId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Response response = responseMapper.toEntity(requestDto);
        response.setResponder(responder);

        Response savedResponse = responseRepository.save(response);

        if (requestDto.getPostType() == PostType.RESPONSE && requestDto.getPostId() != null) {
            Response parent = responseRepository.findById(requestDto.getPostId())
                    .orElseThrow(() -> new RuntimeException("Parent response not found"));
            response.setParent(parent);
        }

        // Update Issue's responses list if it's an issue response
        if (requestDto.getPostType() == PostType.ISSUE) {
            Issue issue = issueRepository.findById(requestDto.getPostId())
                    .orElseThrow(() -> new RuntimeException("Issue not found"));
            issue.getResponses().add(savedResponse);
            issueRepository.save(issue);
            
            // Send email notification to issue creator about the response (async)
            if (issue.getCreatedBy() != null) {
                emailService.sendIssueResponseEmail(issue, savedResponse, issue.getCreatedBy())
                        .thenAccept(result -> {
                            if (result != null && result.getStatus() == EmailStatus.FAILED) {
                                log.warn("Failed to send response email to user {}: {}", issue.getCreatedBy().getId(), result.getMessage());
                            }
                        })
                        .exceptionally(throwable -> {
                            log.error("Error sending response email to user {}: {}", issue.getCreatedBy().getId(), throwable.getMessage());
                            return null;
                        });
            }
        }

        // Handle attachments
        List<Attachment> attachments = null;
        if (requestDto.getAttachments() != null && !requestDto.getAttachments().isEmpty()) {
            attachments = requestDto.getAttachments().stream()
                    .map(attachmentDto -> attachmentMapper.toEntity(attachmentDto, savedResponse.getId(), PostType.RESPONSE))
                    .toList();
            attachments = attachmentRepository.saveAll(attachments);
        }

        return responseMapper.toResponseDto(savedResponse, attachments, responderId);
    }

    public ResponseResponseDto rateResponse(Long id, Long userId, int rating, String feedbackComment) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }

        Response response = responseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Response not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        response.getRatings().put(user, rating);

        if (feedbackComment != null && !feedbackComment.isBlank()) {
            response.setFeedbackcomment(feedbackComment);
        }

        Response savedResponse = responseRepository.save(response);

        List<Attachment> attachments = attachmentRepository.findByParentIdAndParentType(id, PostType.RESPONSE);
        return responseMapper.toResponseDto(savedResponse, attachments, userId);
    }

    public ResponseResponseDto updateResponse(Long id, ResponseRequestDto requestDto, Long currentUserId) {
        Response response = responseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Response not found"));

        if (!response.getResponder().getId().equals(currentUserId)) {
            throw new RuntimeException("You can only update your own responses");
        }

        responseMapper.updateEntity(response, requestDto);
        Response updatedResponse = responseRepository.save(response);

        // Handle attachments update
        if (requestDto.getAttachments() != null) {
            // Remove existing attachments
            attachmentRepository.deleteByParentIdAndParentType(id, PostType.RESPONSE);

            // Add new attachments
            if (!requestDto.getAttachments().isEmpty()) {
                List<Attachment> newAttachments = requestDto.getAttachments().stream()
                        .map(attachmentDto -> attachmentMapper.toEntity(attachmentDto, id, PostType.RESPONSE))
                        .toList();
                attachmentRepository.saveAll(newAttachments);
            }
        }

        List<Attachment> attachments = attachmentRepository.findByParentIdAndParentType(id, PostType.RESPONSE);
        return responseMapper.toResponseDto(updatedResponse, attachments, currentUserId);
    }

    public void deleteResponse(Long id, Long currentUserId) {
        Response response = responseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Response not found"));

        if (!response.getResponder().getId().equals(currentUserId)) {
            throw new RuntimeException("You can only delete your own responses");
        }

        // Remove from Issue's responses list if it's an issue response
        if (response.getPostType() == PostType.ISSUE) {
            Issue issue = issueRepository.findById(response.getPostId())
                    .orElseThrow(() -> new RuntimeException("Issue not found"));
            issue.getResponses().remove(response);
            issueRepository.save(issue);
        }

        // Delete associated attachments
        attachmentRepository.deleteByParentIdAndParentType(id, PostType.RESPONSE);

        responseRepository.delete(response);
    }

    @Transactional(readOnly = true)
    public List<ResponseResponseDto> getResponsesByPostId(Long postId, PostType postType, Long currentUserId) {
        List<Response> responses;

        if (currentUserId != null) {
            responses = responseRepository.findVisibleResponsesByPostIdAndPostTypeForUser(postId, postType, currentUserId);
        } else {
            responses = responseRepository.findByPostIdAndPostTypeAndIsPublicTrue(postId, postType);
        }

        return responses.stream()
                .map(response -> {
                    List<Attachment> attachments = attachmentRepository.findByParentIdAndParentType(response.getId(), PostType.RESPONSE);
                    return responseMapper.toResponseDto(response, attachments, currentUserId);
                })
                .toList();
    }

    @Transactional(readOnly = true)
    public ResponseResponseDto getResponseById(Long id, Long currentUserId) {
        Response response = responseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Response not found"));

        List<Attachment> attachments = attachmentRepository.findByParentIdAndParentType(id, PostType.RESPONSE);
        return responseMapper.toResponseDto(response, attachments, currentUserId);
    }

    public ResponseResponseDto toggleUpvote(Long id, Long userId) {
        Response response = responseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Response not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (response.getUpvotes().contains(user)) {
            response.getUpvotes().remove(user);
        } else {
            response.getUpvotes().add(user);
            response.getDownvotes().remove(user); // Remove from downvotes if present
        }

        Response savedResponse = responseRepository.save(response);
        List<Attachment> attachments = attachmentRepository.findByParentIdAndParentType(id, PostType.RESPONSE);
        return responseMapper.toResponseDto(savedResponse, attachments, userId);
    }

    public ResponseResponseDto toggleDownvote(Long id, Long userId) {
        Response response = responseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Response not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (response.getDownvotes().contains(user)) {
            response.getDownvotes().remove(user);
        } else {
            response.getDownvotes().add(user);
            response.getUpvotes().remove(user); // Remove from upvotes if present
        }

        Response savedResponse = responseRepository.save(response);
        List<Attachment> attachments = attachmentRepository.findByParentIdAndParentType(id, PostType.RESPONSE);
        return responseMapper.toResponseDto(savedResponse, attachments, userId);
    }
}