package com.genoyves.ces.service;

import com.genoyves.ces.dto.request.TopicRequestDto;
import com.genoyves.ces.dto.response.TopicResponseDto;
import com.genoyves.ces.entity.Attachment;
import com.genoyves.ces.entity.Topic;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.PostType;
import com.genoyves.ces.mapper.AttachmentMapper;
import com.genoyves.ces.mapper.TopicMapper;
import com.genoyves.ces.repository.AttachmentRepository;
import com.genoyves.ces.repository.TopicRepository;
import com.genoyves.ces.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class TopicService {

    private final TopicRepository topicRepository;
    private final UserRepository userRepository;
    private final AttachmentRepository attachmentRepository;
    private final TopicMapper topicMapper;
    private final AttachmentMapper attachmentMapper;

    public TopicResponseDto createTopic(TopicRequestDto requestDto, Long userId) {
        User createdBy = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));

        Topic topic = topicMapper.toEntity(requestDto, createdBy);

        // Handle tagged users
        if (requestDto.getTaggedUserIds() != null && !requestDto.getTaggedUserIds().isEmpty()) {
            List<User> taggedUsers = userRepository.findAllById(requestDto.getTaggedUserIds());
            topic.setTaggedUsers(taggedUsers);
        }

        Topic savedTopic = topicRepository.save(topic);

        // Handle attachments
        List<Attachment> attachments = null;
        if (requestDto.getAttachments() != null && !requestDto.getAttachments().isEmpty()) {
            attachments = requestDto.getAttachments().stream()
                    .map(attachmentDto -> attachmentMapper.toEntity(attachmentDto, savedTopic.getId(), PostType.TOPIC))
                    .toList();
            attachmentRepository.saveAll(attachments);
        }

        return topicMapper.toResponseDto(savedTopic, attachments, userId);
    }

    @Transactional(readOnly = true)
    public TopicResponseDto getTopicById(Long id, Long userId) {
        Topic topic = topicRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Topic not found with id: " + id));

        List<Attachment> attachments = attachmentRepository.findByParentIdAndParentType(id, PostType.TOPIC);
        return topicMapper.toResponseDto(topic, attachments, userId);
    }

    @Transactional(readOnly = true)
    public Page<TopicResponseDto> getAllTopics(Pageable pageable, Long userId) {
        Page<Topic> topics = topicRepository.findAll(pageable);
        return topics.map(topic -> {
            List<Attachment> attachments = attachmentRepository.findByParentIdAndParentType(topic.getId(), PostType.TOPIC);
            return topicMapper.toResponseDto(topic, attachments, userId);
        });
    }

   public TopicResponseDto upvoteTopic(Long topicId, Long userId) {
        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new EntityNotFoundException("Topic not found with id: " + topicId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));

        if (topic.getUpvotes().contains(user)) {
            topic.getUpvotes().remove(user); // Remove upvote if already upvoted
        } else {
            topic.getDownvotes().remove(user); // Remove downvote if exists
            topic.getUpvotes().add(user); // Add upvote
        }

        return topicMapper.toResponseDto(topicRepository.save(topic), userId);
    }

    public TopicResponseDto downvoteTopic(Long topicId, Long userId) {
        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new EntityNotFoundException("Topic not found with id: " + topicId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));

        if (topic.getDownvotes().contains(user)) {
            topic.getDownvotes().remove(user); // Remove downvote if already downvoted
        } else {
            topic.getUpvotes().remove(user); // Remove upvote if exists
            topic.getDownvotes().add(user); // Add downvote
        }

        return topicMapper.toResponseDto(topicRepository.save(topic), userId);
    }

    public TopicResponseDto followTopic(Long topicId, Long userId) {
        Topic topic = topicRepository.findById(topicId)
                .orElseThrow(() -> new EntityNotFoundException("Topic not found with id: " + topicId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));

        if (topic.getFollowers().contains(user)) {
            topic.getFollowers().remove(user); // Unfollow
        } else {
            topic.getFollowers().add(user); // Follow
        }

        return topicMapper.toResponseDto(topicRepository.save(topic), userId);
    }

    public TopicResponseDto updateTopic(Long id, TopicRequestDto requestDto, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));

        Topic topic = topicRepository.findByIdAndCreatedBy(id, user)
                .orElseThrow(() -> new EntityNotFoundException("Topic not found or unauthorized"));

        topicMapper.updateEntityFromDto(topic, requestDto);

        // Handle tagged users update
        if (requestDto.getTaggedUserIds() != null) {
            if (requestDto.getTaggedUserIds().isEmpty()) {
                topic.setTaggedUsers(List.of());
            } else {
                List<User> taggedUsers = userRepository.findAllById(requestDto.getTaggedUserIds());
                topic.setTaggedUsers(taggedUsers);
            }
        }

        Topic savedTopic = topicRepository.save(topic);

        // Handle attachments update
        List<Attachment> attachments = null;
        if (requestDto.getAttachments() != null) {
            // Delete existing attachments
            attachmentRepository.deleteByParentIdAndParentType(id, PostType.TOPIC);

            if (!requestDto.getAttachments().isEmpty()) {
                // Save new attachments
                attachments = requestDto.getAttachments().stream()
                        .map(attachmentDto -> attachmentMapper.toEntity(attachmentDto, savedTopic.getId(), PostType.TOPIC))
                        .toList();
                attachmentRepository.saveAll(attachments);
            }
        } else {
            attachments = attachmentRepository.findByParentIdAndParentType(id, PostType.TOPIC);
        }

        return topicMapper.toResponseDto(savedTopic, attachments, userId);
    }

    public void deleteTopic(Long id, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));

        Topic topic = topicRepository.findByIdAndCreatedBy(id, user)
                .orElseThrow(() -> new EntityNotFoundException("Topic not found or unauthorized"));

        // Delete associated attachments
        attachmentRepository.deleteByParentIdAndParentType(id, PostType.TOPIC);

        topicRepository.delete(topic);
    }

    @Transactional(readOnly = true)
    public Page<TopicResponseDto> getTopicsByUser(Long userId, Pageable pageable) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User not found with id: " + userId));

        Page<Topic> topics = topicRepository.findByCreatedBy(user, pageable);
        return topics.map(topic -> {
            List<Attachment> attachments = attachmentRepository.findByParentIdAndParentType(topic.getId(), PostType.TOPIC);
            return topicMapper.toResponseDto(topic, attachments, userId);
        });
    }

    // In src/main/java/com/genoyves/ces/service/TopicService.java

    @Transactional(readOnly = true)
    public Page<TopicResponseDto> searchTopics(String keyword, Pageable pageable, Long userId) {
        Page<Topic> topics = topicRepository.findByKeyword(keyword, pageable);
        return topics.map(topic -> {
            List<Attachment> attachments = attachmentRepository.findByParentIdAndParentType(topic.getId(), PostType.TOPIC);
            return topicMapper.toResponseDto(topic, attachments, userId);
        });
    }
}