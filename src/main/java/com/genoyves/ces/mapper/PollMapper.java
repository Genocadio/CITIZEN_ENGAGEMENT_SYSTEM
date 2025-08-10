package com.genoyves.ces.mapper;

import com.genoyves.ces.dto.response.*;
import com.genoyves.ces.entity.Poll;
import com.genoyves.ces.entity.PollOption;
import com.genoyves.ces.repository.PollResponseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class PollMapper {

    private final PollResponseRepository pollResponseRepository;

    public PollResponseDto toResponseDto(Poll poll, Long userId) {
        PollResponseDto dto = new PollResponseDto();
        dto.setId(poll.getId());
        dto.setTitle(poll.getTitle());
        dto.setDescription(poll.getDescription());
        dto.setCreatorName(poll.getCreator().getFirstName() + " " + poll.getCreator().getLastName());
        dto.setIsActive(poll.getIsActive());
        dto.setExpiresAt(poll.getExpiresAt());
        dto.setCreatedAt(poll.getCreatedAt());

        int totalResponses = pollResponseRepository.countByPollId(poll.getId());
        dto.setTotalResponses(totalResponses);

        List<PollOptionResponseDto> optionDtos = poll.getOptions().stream()
                .map(option -> {
                    PollOptionResponseDto optionDto = new PollOptionResponseDto();
                    optionDto.setId(option.getId());
                    optionDto.setOptionText(option.getOptionText());

                    int voteCount = pollResponseRepository.countBySelectedOptionId(option.getId());
                    optionDto.setVoteCount(voteCount);
                    optionDto.setPercentage(totalResponses > 0 ? (double) voteCount / totalResponses * 100 : 0);

                    return optionDto;
                })
                .collect(Collectors.toList());

        dto.setOptions(optionDtos);

        if (userId != null) {
            boolean hasResponded = pollResponseRepository.existsByPollIdAndUserId(poll.getId(), userId);
            dto.setHasUserResponded(hasResponded);

            if (hasResponded) {
                Long selectedOptionId = pollResponseRepository.findSelectedOptionIdByPollIdAndUserId(poll.getId(), userId);
                dto.setUserSelectedOptionId(selectedOptionId);
            }
        }

        return dto;
    }

    public PollStatsResponseDto toStatsDto(Poll poll) {
        PollStatsResponseDto dto = new PollStatsResponseDto();
        dto.setPollId(poll.getId());
        dto.setTitle(poll.getTitle());
        dto.setCreatedAt(poll.getCreatedAt());

        int totalResponses = pollResponseRepository.countByPollId(poll.getId());
        dto.setTotalResponses(totalResponses);

        List<PollOptionStatsDto> optionStats = poll.getOptions().stream()
                .map(option -> {
                    PollOptionStatsDto statsDto = new PollOptionStatsDto();
                    statsDto.setOptionId(option.getId());
                    statsDto.setOptionText(option.getOptionText());

                    int voteCount = pollResponseRepository.countBySelectedOptionId(option.getId());
                    statsDto.setVoteCount(voteCount);
                    statsDto.setPercentage(totalResponses > 0 ? (double) voteCount / totalResponses * 100 : 0);

                    return statsDto;
                })
                .collect(Collectors.toList());

        dto.setOptionStats(optionStats);
        return dto;
    }
}