package com.genoyves.ces.service;

import com.genoyves.ces.dto.request.CreatePollRequestDto;
import com.genoyves.ces.dto.request.PollResponseRequestDto;
import com.genoyves.ces.dto.response.PollResponseDto;
import com.genoyves.ces.dto.response.PollStatsResponseDto;
import com.genoyves.ces.entity.Poll;
import com.genoyves.ces.entity.PollOption;
import com.genoyves.ces.entity.PollResponse;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.mapper.PollMapper;
import com.genoyves.ces.repository.PollRepository;
import com.genoyves.ces.repository.PollOptionRepository;
import com.genoyves.ces.repository.PollResponseRepository;
import com.genoyves.ces.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
@Transactional
public class PollService {

    private final PollRepository pollRepository;
    private final PollOptionRepository pollOptionRepository;
    private final PollResponseRepository pollResponseRepository;
    private final UserRepository userRepository;
    private final PollMapper pollMapper;

    @Transactional
    public PollResponseDto createPoll(CreatePollRequestDto request, Long creatorId) {
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Poll poll = new Poll();
        poll.setTitle(request.getTitle());
        poll.setDescription(request.getDescription());
        poll.setCreator(creator);
        poll.setIsActive(true);
        poll.setExpiresAt(request.getExpiresAt());

        Poll savedPoll = pollRepository.save(poll);

        // Create poll options
        List<PollOption> options = IntStream.range(0, request.getOptions().size())
                .mapToObj(i -> {
                    PollOption option = new PollOption();
                    option.setOptionText(request.getOptions().get(i));
                    option.setPoll(savedPoll);
                    return option;
                })
                .toList();

        pollOptionRepository.saveAll(options);
        savedPoll.setOptions(options);

        return pollMapper.toResponseDto(savedPoll, null);
    }

    @Transactional
    public void respondToPoll(PollResponseRequestDto request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Poll poll = pollRepository.findById(request.getPollId())
                .orElseThrow(() -> new RuntimeException("Poll not found"));

        PollOption option = pollOptionRepository.findById(request.getSelectedOptionId())
                .orElseThrow(() -> new RuntimeException("Poll option not found"));

        // Validate poll is active and not expired
        if (!poll.getIsActive() || (poll.getExpiresAt() != null && poll.getExpiresAt().isBefore(LocalDateTime.now()))) {
            throw new RuntimeException("Poll is no longer active");
        }

        // Check if user already responded
        if (pollResponseRepository.existsByPollIdAndUserId(poll.getId(), userId)) {
            throw new RuntimeException("User has already responded to this poll");
        }

        // Validate option belongs to poll
        if (!option.getPoll().getId().equals(poll.getId())) {
            throw new RuntimeException("Selected option does not belong to this poll");
        }

        PollResponse response = new PollResponse();
        response.setPoll(poll);
        response.setUser(user);
        response.setSelectedOption(option);

        pollResponseRepository.save(response);
    }

    @Transactional(readOnly = true)
    public Page<PollResponseDto> getAllPolls(Pageable pageable, Long userId) {
        Page<Poll> polls = pollRepository.findAllByIsActiveTrueOrderByCreatedAtDesc(pageable);
        return polls.map(poll -> pollMapper.toResponseDto(poll, userId));
    }

    @Transactional(readOnly = true)
    public Page<PollResponseDto> getUserCreatedPolls(Long userId, Pageable pageable) {
        Page<Poll> polls = pollRepository.findAllByCreatorIdOrderByCreatedAtDesc(userId, pageable);
        return polls.map(poll -> pollMapper.toResponseDto(poll, userId));
    }

    @Transactional(readOnly = true)
    public PollResponseDto getPollById(Long pollId, Long userId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new RuntimeException("Poll not found"));
        return pollMapper.toResponseDto(poll, userId);
    }

    @Transactional(readOnly = true)
    public PollStatsResponseDto getPollStats(Long pollId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new RuntimeException("Poll not found"));
        return pollMapper.toStatsDto(poll);
    }

    @Transactional
    public void deletePoll(Long pollId, Long userId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new RuntimeException("Poll not found"));

        if (!poll.getCreator().getId().equals(userId)) {
            throw new RuntimeException("User is not authorized to delete this poll");
        }

        pollRepository.delete(poll);
    }

    @Transactional
    public PollResponseDto updatePoll(Long pollId, CreatePollRequestDto request, Long userId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new RuntimeException("Poll not found"));

        if (!poll.getCreator().getId().equals(userId)) {
            throw new RuntimeException("User is not authorized to update this poll");
        }

        // Check if poll has responses
        if (pollResponseRepository.countByPollId(pollId) > 0) {
            throw new RuntimeException("Cannot update poll that already has responses");
        }

        poll.setTitle(request.getTitle());
        poll.setDescription(request.getDescription());
        poll.setExpiresAt(request.getExpiresAt());

        // Update options
        pollOptionRepository.deleteByPollId(pollId);

        List<PollOption> newOptions = IntStream.range(0, request.getOptions().size())
                .mapToObj(i -> {
                    PollOption option = new PollOption();
                    option.setOptionText(request.getOptions().get(i));
                    option.setPoll(poll);
                    return option;
                })
                .toList();

        pollOptionRepository.saveAll(newOptions);
        poll.setOptions(newOptions);

        Poll updatedPoll = pollRepository.save(poll);
        return pollMapper.toResponseDto(updatedPoll, userId);
    }

    @Transactional
    public void togglePollStatus(Long pollId, Long userId) {
        Poll poll = pollRepository.findById(pollId)
                .orElseThrow(() -> new RuntimeException("Poll not found"));

        if (!poll.getCreator().getId().equals(userId)) {
            throw new RuntimeException("User is not authorized to toggle this poll status");
        }

        poll.setIsActive(!poll.getIsActive());
        pollRepository.save(poll);
    }
}



