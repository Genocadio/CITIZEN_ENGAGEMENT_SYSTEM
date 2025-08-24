package com.genoyves.ces.service;

import com.genoyves.ces.dto.request.TopicReplyRequestDto;
import com.genoyves.ces.dto.response.TopicReplyResponseDto;
import com.genoyves.ces.entity.Attachment;
import com.genoyves.ces.entity.Topic;
import com.genoyves.ces.entity.TopicReply;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.PostType;
import com.genoyves.ces.exception.ResourceNotFoundException;
import com.genoyves.ces.mapper.AttachmentMapper;
import com.genoyves.ces.mapper.TopicReplyMapper;
import com.genoyves.ces.repository.AttachmentRepository;
import com.genoyves.ces.repository.TopicReplyRepository;
import com.genoyves.ces.repository.TopicRepository;
import com.genoyves.ces.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class TopicReplyService {

    private final TopicReplyRepository topicReplyRepository;
    private final TopicRepository topicRepository;
    private final UserRepository userRepository;
    private final AttachmentRepository attachmentRepository;
    private final TopicReplyMapper topicReplyMapper;
    private final AttachmentMapper attachmentMapper;

    @Transactional
    public TopicReplyResponseDto createReply(TopicReplyRequestDto requestDto, Long userId) {
        log.info("Creating reply for topic {} by user {}", requestDto.getTopicId(), userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Topic topic = topicRepository.findById(requestDto.getTopicId())
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found"));

        TopicReply parentReply = null;
        if (requestDto.getParentReplyId() != null) {
            parentReply = topicReplyRepository.findById(requestDto.getParentReplyId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent reply not found"));
        }

        TopicReply reply = topicReplyMapper.toEntity(requestDto, user, topic, parentReply);
        TopicReply savedReply = topicReplyRepository.save(reply);

        // Handle attachments
        List<Attachment> attachments = null;
        if (requestDto.getAttachments() != null && !requestDto.getAttachments().isEmpty()) {
            attachments = requestDto.getAttachments().stream()
                    .map(attachmentDto -> attachmentMapper.toEntity(attachmentDto, savedReply.getId(), PostType.TOPIC_REPLY))
                    .toList();
            attachments = attachmentRepository.saveAll(attachments);
        }

        log.info("Successfully created reply with id {}", savedReply.getId());
        return topicReplyMapper.toResponseDto(savedReply, attachments, userId);
    }

    public TopicReplyResponseDto getReplyById(Long id, Long userId) {
        TopicReply reply = topicReplyRepository.findByIdWithDetails(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reply not found"));

        List<Attachment> attachments = attachmentRepository.findByParentIdAndParentType(id, PostType.TOPIC_REPLY);
        return topicReplyMapper.toResponseDto(reply, attachments, userId);
    }

    public Page<TopicReplyResponseDto> getTopLevelRepliesByTopicId(Long topicId, Pageable pageable, Long userId) {
        Page<TopicReply> replies = topicReplyRepository.findTopLevelRepliesByTopicId(topicId, pageable);
        return replies.map(reply -> {
            List<Attachment> attachments = attachmentRepository.findByParentIdAndParentType(reply.getId(), PostType.TOPIC_REPLY);
            return topicReplyMapper.toResponseDto(reply, attachments,  userId);
        });
    }

    public Page<TopicReplyResponseDto> getTopLevelRepliesByTopicIdOrderByUpvotes(Long topicId, Pageable pageable, Long userId) {
        Page<TopicReply> replies = topicReplyRepository.findTopLevelRepliesByTopicIdOrderByUpvotes(topicId, pageable);
        return replies.map(reply -> {
            List<Attachment> attachments = attachmentRepository.findByParentIdAndParentType(reply.getId(), PostType.TOPIC_REPLY);
            return topicReplyMapper.toResponseDto(reply, attachments, userId);
        });
    }

    public List<TopicReplyResponseDto> getChildRepliesByParentId(Long parentReplyId, Long userId) {
        List<TopicReply> childReplies = topicReplyRepository.findChildRepliesByParentId(parentReplyId);
        return childReplies.stream()
                .map(reply -> {
                    List<Attachment> attachments = attachmentRepository.findByParentIdAndParentType(reply.getId(), PostType.TOPIC_REPLY);
                    return topicReplyMapper.toResponseDto(reply, attachments,  userId);
                })
                .toList();
    }

    public Page<TopicReplyResponseDto> getRepliesByUserId(Long userId, Pageable pageable) {
        Page<TopicReply> replies = topicReplyRepository.findByCreatedByUserId(userId, pageable);
        return replies.map(reply -> {
            List<Attachment> attachments = attachmentRepository.findByParentIdAndParentType(reply.getId(), PostType.TOPIC_REPLY);
            return topicReplyMapper.toResponseDto(reply, attachments,  userId);
        });
    }

    @Transactional
    public TopicReplyResponseDto handleUpvote(Long replyId, Long userId) {
        log.info("Handling upvote for reply {} by user {}", replyId, userId);

        TopicReply reply = topicReplyRepository.findById(replyId)
                .orElseThrow(() -> new ResourceNotFoundException("Reply not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (reply.getUpvotes().contains(user)) {
            reply.getUpvotes().remove(user); // Remove upvote if already upvoted
            log.info("Removed upvote for reply {} by user {}", replyId, userId);
        } else {
            reply.getUpvotes().add(user); // Add upvote
            reply.getDownvotes().remove(user); // Remove downvote if downvoted
            log.info("Added upvote for reply {} by user {}", replyId, userId);
        }
        List<Attachment> attachments = attachmentRepository.findByParentIdAndParentType(reply.getId(), PostType.TOPIC_REPLY);
        return topicReplyMapper.toResponseDto(topicReplyRepository.save(reply), attachments, userId);
    }

    @Transactional
    public TopicReplyResponseDto handleDownvote(Long replyId, Long userId) {
        log.info("Handling downvote for reply {} by user {}", replyId, userId);

        TopicReply reply = topicReplyRepository.findById(replyId)
                .orElseThrow(() -> new ResourceNotFoundException("Reply not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (reply.getDownvotes().contains(user)) {
            reply.getDownvotes().remove(user); // Remove downvote if already downvoted
            log.info("Removed downvote for reply {} by user {}", replyId, userId);
        } else {
            reply.getDownvotes().add(user); // Add downvote
            reply.getUpvotes().remove(user); // Remove upvote if upvoted
            log.info("Added downvote for reply {} by user {}", replyId, userId);
        }
        List<Attachment> attachments = attachmentRepository.findByParentIdAndParentType(reply.getId(), PostType.TOPIC_REPLY);
//        topicReplyRepository.save(reply);
        return topicReplyMapper.toResponseDto(reply, attachments, userId);
    }
    @Transactional
    public TopicReplyResponseDto updateReply(Long id, TopicReplyRequestDto requestDto, Long userId) {
        log.info("Updating reply {} by user {}", id, userId);

        TopicReply reply = topicReplyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reply not found"));

        if (!reply.getCreatedBy().getId().equals(userId)) {
            throw new IllegalArgumentException("User not authorized to update this reply");
        }

        topicReplyMapper.updateEntityFromDto(reply, requestDto);
        TopicReply updatedReply = topicReplyRepository.save(reply);

        // Handle attachments update
        if (requestDto.getAttachments() != null) {
            // Remove existing attachments
            attachmentRepository.deleteByParentIdAndParentType(id, PostType.TOPIC_REPLY);

            // Add new attachments
            if (!requestDto.getAttachments().isEmpty()) {
                List<Attachment> newAttachments = requestDto.getAttachments().stream()
                        .map(attachmentDto -> attachmentMapper.toEntity(attachmentDto, id, PostType.TOPIC_REPLY))
                        .toList();
                attachmentRepository.saveAll(newAttachments);
            }
        }

        List<Attachment> attachments = attachmentRepository.findByParentIdAndParentType(id, PostType.TOPIC_REPLY);
        log.info("Successfully updated reply {}", id);
        return topicReplyMapper.toResponseDto(updatedReply, attachments,  userId);
    }

    @Transactional
    public void deleteReply(Long id, Long userId) {
        log.info("Deleting reply {} by user {}", id, userId);

        TopicReply reply = topicReplyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reply not found"));

        if (!reply.getCreatedBy().getId().equals(userId)) {
            throw new IllegalArgumentException("User not authorized to delete this reply");
        }

        // Delete associated attachments
        attachmentRepository.deleteByParentIdAndParentType(id, PostType.TOPIC_REPLY);

        topicReplyRepository.delete(reply);
        log.info("Successfully deleted reply {}", id);
    }

    public long getReplyCountByTopicId(Long topicId) {
        return topicReplyRepository.countByTopicId(topicId);
    }
}