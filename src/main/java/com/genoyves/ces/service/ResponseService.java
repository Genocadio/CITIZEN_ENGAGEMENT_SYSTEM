package com.genoyves.ces.service;

import com.genoyves.ces.dto.request.ResponseRequestDto;
import com.genoyves.ces.dto.response.ResponseResponseDto;
import com.genoyves.ces.entity.Issue;
import com.genoyves.ces.entity.Response;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.PostType;
import com.genoyves.ces.mapper.ResponseMapper;
import com.genoyves.ces.repository.IssueRepository;
import com.genoyves.ces.repository.ResponseRepository;
import com.genoyves.ces.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ResponseService {

    private final ResponseRepository responseRepository;
    private final UserRepository userRepository;
    private final IssueRepository issueRepository;
    private final ResponseMapper responseMapper;

    public ResponseResponseDto createResponse(ResponseRequestDto requestDto, Long responderId) {
        User responder = userRepository.findById(responderId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Response response = responseMapper.toEntity(requestDto);
        response.setResponder(responder);

        Response savedResponse = responseRepository.save(response);

        // Update Issue's responses list if it's an issue response
        if (requestDto.getPostType() == PostType.ISSUE) {
            Issue issue = issueRepository.findById(requestDto.getPostId())
                    .orElseThrow(() -> new RuntimeException("Issue not found"));
            issue.getResponses().add(savedResponse);
            issueRepository.save(issue);
        }

        return responseMapper.toResponseDto(savedResponse, responderId);
    }

    public ResponseResponseDto updateResponse(Long id, ResponseRequestDto requestDto, Long currentUserId) {
        Response response = responseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Response not found"));

        if (!response.getResponder().getId().equals(currentUserId)) {
            throw new RuntimeException("You can only update your own responses");
        }

        responseMapper.updateEntity(response, requestDto);
        Response updatedResponse = responseRepository.save(response);
        return responseMapper.toResponseDto(updatedResponse, currentUserId);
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
                .map(response -> responseMapper.toResponseDto(response, currentUserId))
                .toList();
    }

    @Transactional(readOnly = true)
    public ResponseResponseDto getResponseById(Long id, Long currentUserId) {
        Response response = responseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Response not found"));

        return responseMapper.toResponseDto(response, currentUserId);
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
        return responseMapper.toResponseDto(savedResponse, userId);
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
        return responseMapper.toResponseDto(savedResponse, userId);
    }
}