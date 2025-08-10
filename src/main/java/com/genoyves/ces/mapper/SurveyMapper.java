package com.genoyves.ces.mapper;

import com.genoyves.ces.dto.response.*;
import com.genoyves.ces.entity.*;
import com.genoyves.ces.enums.PostType;
import com.genoyves.ces.enums.QuestionType;
import com.genoyves.ces.repository.*;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class SurveyMapper {

    private final SurveySubmissionRepository surveySubmissionRepository;
    private final SurveyAnswerRepository surveyAnswerRepository;
    private final AttachmentRepository attachmentRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final ObjectMapper objectMapper;

    public SurveyResponseDto toResponseDto(Survey survey, Long userId) {
        SurveyResponseDto dto = new SurveyResponseDto();
        dto.setId(survey.getId());
        dto.setTitle(survey.getTitle());
        dto.setDescription(survey.getDescription());
        dto.setCreatorName(survey.getCreator().getFirstName() + " " + survey.getCreator().getLastName());
        dto.setIsActive(survey.getIsActive());
        dto.setExpiresAt(survey.getExpiresAt());
        dto.setCreatedAt(survey.getCreatedAt());

        int totalSubmissions = surveySubmissionRepository.countBySurveyId(survey.getId());
        dto.setTotalSubmissions(totalSubmissions);

        List<SurveyQuestionResponseDto> questionDtos = survey.getQuestions().stream()
                .sorted((q1, q2) -> Integer.compare(q1.getQuestionOrder(), q2.getQuestionOrder()))
                .map(this::toQuestionResponseDto)
                .collect(Collectors.toList());

        dto.setQuestions(questionDtos);

        if (userId != null) {
            boolean hasSubmitted = surveySubmissionRepository.existsBySurveyIdAndUserId(survey.getId(), userId);
            dto.setHasUserSubmitted(hasSubmitted);
        }

        return dto;
    }

    private SurveyQuestionResponseDto toQuestionResponseDto(SurveyQuestion question) {
        SurveyQuestionResponseDto dto = new SurveyQuestionResponseDto();
        dto.setId(question.getId());
        dto.setQuestionText(question.getQuestionText());
        dto.setQuestionType(question.getQuestionType());
        dto.setIsRequired(question.getIsRequired());
        dto.setQuestionOrder(question.getQuestionOrder());

        // Get options for choice questions
        if (question.getQuestionType() == QuestionType.SINGLE_CHOICE ||
                question.getQuestionType() == QuestionType.MULTIPLE_CHOICE) {

            List<QuestionOptionResponseDto> optionDtos = question.getOptions().stream()
                    .sorted((o1, o2) -> Integer.compare(o1.getOptionOrder(), o2.getOptionOrder()))
                    .map(this::toOptionResponseDto)
                    .collect(Collectors.toList());
            dto.setOptions(optionDtos);
        }

        // Get attachments
        List<Attachment> attachments = attachmentRepository.findByParentIdAndParentType(
                question.getId(), PostType.SURVEY_QUESTION);
        List<AttachmentResponseDto> attachmentDtos = attachments.stream()
                .map(this::toAttachmentResponseDto)
                .collect(Collectors.toList());
        dto.setAttachments(attachmentDtos);

        return dto;
    }

    private QuestionOptionResponseDto toOptionResponseDto(QuestionOption option) {
        QuestionOptionResponseDto dto = new QuestionOptionResponseDto();
        dto.setId(option.getId());
        dto.setOptionText(option.getOptionText());
        dto.setOptionOrder(option.getOptionOrder());
        return dto;
    }

    private AttachmentResponseDto toAttachmentResponseDto(Attachment attachment) {
        AttachmentResponseDto dto = new AttachmentResponseDto();
        dto.setId(attachment.getId());
        dto.setUrl(attachment.getUrl());
        dto.setType(attachment.getType());
        return dto;
    }

    public SurveySubmissionResponseDto toSubmissionResponseDto(SurveySubmission submission) {
        SurveySubmissionResponseDto dto = new SurveySubmissionResponseDto();
        dto.setId(submission.getId());
        dto.setSurveyId(submission.getSurvey().getId());
        dto.setSurveyTitle(submission.getSurvey().getTitle());
        dto.setIsCompleted(submission.getIsCompleted());
        dto.setCreatedAt(submission.getCreatedAt());
        dto.setUpdatedAt(submission.getUpdatedAt());

        List<SurveyAnswerResponseDto> answerDtos = submission.getAnswers().stream()
                .map(this::toAnswerResponseDto)
                .collect(Collectors.toList());
        dto.setAnswers(answerDtos);

        return dto;
    }

    private SurveyAnswerResponseDto toAnswerResponseDto(SurveyAnswer answer) {
        SurveyAnswerResponseDto dto = new SurveyAnswerResponseDto();
        dto.setId(answer.getId());
        dto.setQuestionId(answer.getQuestion().getId());
        dto.setQuestionText(answer.getQuestion().getQuestionText());
        dto.setQuestionType(answer.getQuestion().getQuestionType());
        dto.setTextAnswer(answer.getTextAnswer());
        dto.setAnsweredAt(answer.getAnsweredAt());

        // Handle single choice
        if (answer.getSelectedOption() != null) {
            dto.setSelectedOptionId(answer.getSelectedOption().getId());
            dto.setSelectedOptionText(answer.getSelectedOption().getOptionText());
        }

        // Handle multiple choice
        if (answer.getSelectedOptions() != null) {
            try {
                List<Long> optionIds = objectMapper.readValue(
                        answer.getSelectedOptions(),
                        new TypeReference<List<Long>>() {}
                );

                List<String> optionTexts = optionIds.stream()
                        .map(optionId -> {
                            return questionOptionRepository.findById(optionId)
                                    .map(QuestionOption::getOptionText)
                                    .orElse("Unknown option");
                        })
                        .collect(Collectors.toList());

                dto.setSelectedOptionsText(optionTexts);
            } catch (Exception e) {
                log.error("Error parsing selected options JSON: {}", answer.getSelectedOptions(), e);
                dto.setSelectedOptionsText(new ArrayList<>());
            }
        }

        return dto;
    }

    public SurveyStatsResponseDto toStatsDto(Survey survey) {
        SurveyStatsResponseDto dto = new SurveyStatsResponseDto();
        dto.setSurveyId(survey.getId());
        dto.setTitle(survey.getTitle());
        dto.setCreatedAt(survey.getCreatedAt());

        int totalSubmissions = surveySubmissionRepository.countBySurveyId(survey.getId());
        int completedSubmissions = surveySubmissionRepository.countBySurveyIdAndIsCompleted(survey.getId(), true);

        dto.setTotalSubmissions(totalSubmissions);
        dto.setCompletedSubmissions(completedSubmissions);

        List<QuestionStatsDto> questionStats = survey.getQuestions().stream()
                .sorted((q1, q2) -> Integer.compare(q1.getQuestionOrder(), q2.getQuestionOrder()))
                .map(this::toQuestionStatsDto)
                .collect(Collectors.toList());

        dto.setQuestionStats(questionStats);
        return dto;
    }

    private QuestionStatsDto toQuestionStatsDto(SurveyQuestion question) {
        QuestionStatsDto dto = new QuestionStatsDto();
        dto.setQuestionId(question.getId());
        dto.setQuestionText(question.getQuestionText());
        dto.setQuestionType(question.getQuestionType());

        int totalAnswers = surveyAnswerRepository.countByQuestionId(question.getId());
        dto.setTotalAnswers(totalAnswers);

        if (question.getQuestionType() == QuestionType.SINGLE_CHOICE) {
            List<OptionStatsDto> optionStats = question.getOptions().stream()
                    .map(option -> {
                        OptionStatsDto optionDto = new OptionStatsDto();
                        optionDto.setOptionId(option.getId());
                        optionDto.setOptionText(option.getOptionText());

                        int count = surveyAnswerRepository.countBySelectedOptionId(option.getId());
                        optionDto.setCount(count);
                        optionDto.setPercentage(totalAnswers > 0 ? (double) count / totalAnswers * 100 : 0);

                        return optionDto;
                    })
                    .collect(Collectors.toList());
            dto.setOptionStats(optionStats);

        } else if (question.getQuestionType() == QuestionType.MULTIPLE_CHOICE) {
            List<OptionStatsDto> optionStats = question.getOptions().stream()
                    .map(option -> {
                        OptionStatsDto optionDto = new OptionStatsDto();
                        optionDto.setOptionId(option.getId());
                        optionDto.setOptionText(option.getOptionText());

                        // Count how many times this option was selected in multiple choice answers
                        int count = surveyAnswerRepository.countByQuestionIdAndSelectedOptionsContaining(
                                question.getId(), option.getId().toString());
                        optionDto.setCount(count);
                        optionDto.setPercentage(totalAnswers > 0 ? (double) count / totalAnswers * 100 : 0);

                        return optionDto;
                    })
                    .collect(Collectors.toList());
            dto.setOptionStats(optionStats);

        } else if (question.getQuestionType() == QuestionType.TEXT_INPUT ||
                question.getQuestionType() == QuestionType.SHORT_TEXT ||
                question.getQuestionType() == QuestionType.LONG_TEXT) {

            List<String> textAnswers = surveyAnswerRepository.findTextAnswersByQuestionId(question.getId());
            dto.setTextAnswers(textAnswers);
        }

        return dto;
    }
}
