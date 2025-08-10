package com.genoyves.ces.service;

import com.genoyves.ces.dto.request.CreateSurveyRequestDto;
import com.genoyves.ces.dto.request.SurveySubmissionRequestDto;
import com.genoyves.ces.dto.request.SurveyAnswerRequestDto;
import com.genoyves.ces.dto.response.SurveyResponseDto;
import com.genoyves.ces.dto.response.SurveySubmissionResponseDto;
import com.genoyves.ces.dto.response.SurveyStatsResponseDto;
import com.genoyves.ces.entity.*;
import com.genoyves.ces.enums.PostType;
import com.genoyves.ces.enums.QuestionType;
import com.genoyves.ces.mapper.SurveyMapper;
import com.genoyves.ces.repository.*;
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
public class SurveyService {

    private final SurveyRepository surveyRepository;
    private final SurveyQuestionRepository surveyQuestionRepository;
    private final QuestionOptionRepository questionOptionRepository;
    private final SurveySubmissionRepository surveySubmissionRepository;
    private final SurveyAnswerRepository surveyAnswerRepository;
    private final UserRepository userRepository;
    private final AttachmentRepository attachmentRepository;
    private final SurveyMapper surveyMapper;

    @Transactional
    public SurveyResponseDto createSurvey(CreateSurveyRequestDto request, Long creatorId) {
        User creator = userRepository.findById(creatorId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Survey survey = new Survey();
        survey.setTitle(request.getTitle());
        survey.setDescription(request.getDescription());
        survey.setCreator(creator);
        survey.setIsActive(true);
        survey.setExpiresAt(request.getExpiresAt());

        Survey savedSurvey = surveyRepository.save(survey);

        // Create questions
        List<SurveyQuestion> questions = IntStream.range(0, request.getQuestions().size())
                .mapToObj(i -> {
                    var questionRequest = request.getQuestions().get(i);

                    SurveyQuestion question = new SurveyQuestion();
                    question.setSurvey(savedSurvey);
                    question.setQuestionText(questionRequest.getQuestionText());
                    question.setQuestionType(questionRequest.getQuestionType());
                    question.setIsRequired(questionRequest.getIsRequired());
                    question.setQuestionOrder(questionRequest.getQuestionOrder() != null ?
                            questionRequest.getQuestionOrder() : i + 1);

                    return question;
                })
                .toList();

        List<SurveyQuestion> savedQuestions = surveyQuestionRepository.saveAll(questions);

        // Create options for choice questions and attachments
        for (int i = 0; i < savedQuestions.size(); i++) {
            SurveyQuestion question = savedQuestions.get(i);
            var questionRequest = request.getQuestions().get(i);

            // Create options for choice questions
            if (questionRequest.getQuestionType() == QuestionType.SINGLE_CHOICE ||
                    questionRequest.getQuestionType() == QuestionType.MULTIPLE_CHOICE) {

                if (questionRequest.getOptions() != null && !questionRequest.getOptions().isEmpty()) {
                    List<QuestionOption> options = IntStream.range(0, questionRequest.getOptions().size())
                            .mapToObj(j -> {
                                QuestionOption option = new QuestionOption();
                                option.setQuestion(question);
                                option.setOptionText(questionRequest.getOptions().get(j));
                                option.setOptionOrder(j + 1);
                                return option;
                            })
                            .toList();

                    questionOptionRepository.saveAll(options);
                }
            }

            // Create attachments if present
            if (questionRequest.getAttachments() != null && !questionRequest.getAttachments().isEmpty()) {
                List<Attachment> attachments = questionRequest.getAttachments().stream()
                        .map(attachmentRequest -> {
                            Attachment attachment = new Attachment();
                            attachment.setUrl(attachmentRequest.getUrl());
                            attachment.setType(attachmentRequest.getType());
                            attachment.setParentId(question.getId());
                            attachment.setParentType(PostType.SURVEY_QUESTION);
                            return attachment;
                        })
                        .toList();

                attachmentRepository.saveAll(attachments);
            }
        }

        savedSurvey.setQuestions(savedQuestions);
        return surveyMapper.toResponseDto(savedSurvey, null);
    }

    @Transactional
    public SurveySubmissionResponseDto submitSurvey(SurveySubmissionRequestDto request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Survey survey = surveyRepository.findById(request.getSurveyId())
                .orElseThrow(() -> new RuntimeException("Survey not found"));

        // Validate survey is active and not expired
        if (!survey.getIsActive() || (survey.getExpiresAt() != null && survey.getExpiresAt().isBefore(LocalDateTime.now()))) {
            throw new RuntimeException("Survey is no longer active");
        }

        // Check if user already submitted
        if (surveySubmissionRepository.existsBySurveyIdAndUserId(survey.getId(), userId)) {
            throw new RuntimeException("User has already submitted this survey");
        }

        // Validate all required questions are answered
        validateRequiredQuestions(survey, request.getAnswers());

        // Create submission
        SurveySubmission submission = new SurveySubmission();
        submission.setSurvey(survey);
        submission.setUser(user);
        submission.setIsCompleted(true);

        SurveySubmission savedSubmission = surveySubmissionRepository.save(submission);

        // Create answers
        List<SurveyAnswer> answers = request.getAnswers().stream()
                .map(answerRequest -> createSurveyAnswer(answerRequest, savedSubmission))
                .toList();

        surveyAnswerRepository.saveAll(answers);
        savedSubmission.setAnswers(answers);

        return surveyMapper.toSubmissionResponseDto(savedSubmission);
    }

    private void validateRequiredQuestions(Survey survey, List<SurveyAnswerRequestDto> answers) {
        List<Long> answeredQuestionIds = answers.stream()
                .map(SurveyAnswerRequestDto::getQuestionId)
                .toList();

        List<SurveyQuestion> requiredQuestions = survey.getQuestions().stream()
                .filter(q -> q.getIsRequired())
                .toList();

        for (SurveyQuestion requiredQuestion : requiredQuestions) {
            if (!answeredQuestionIds.contains(requiredQuestion.getId())) {
                throw new RuntimeException("Required question not answered: " + requiredQuestion.getQuestionText());
            }
        }
    }

    private SurveyAnswer createSurveyAnswer(SurveyAnswerRequestDto request, SurveySubmission submission) {
        SurveyQuestion question = surveyQuestionRepository.findById(request.getQuestionId())
                .orElseThrow(() -> new RuntimeException("Question not found"));

        SurveyAnswer answer = new SurveyAnswer();
        answer.setSubmission(submission);
        answer.setQuestion(question);

        switch (question.getQuestionType()) {
            case SINGLE_CHOICE:
                if (request.getSelectedOptionId() != null) {
                    QuestionOption option = questionOptionRepository.findById(request.getSelectedOptionId())
                            .orElseThrow(() -> new RuntimeException("Option not found"));
                    answer.setSelectedOption(option);
                }
                break;

            case MULTIPLE_CHOICE:
                if (request.getSelectedOptionIds() != null && !request.getSelectedOptionIds().isEmpty()) {
                    // Store as JSON string
                    String selectedOptionsJson = request.getSelectedOptionIds().toString();
                    answer.setSelectedOptions(selectedOptionsJson);
                }
                break;

            case TEXT_INPUT:
            case SHORT_TEXT:
            case LONG_TEXT:
                answer.setTextAnswer(request.getTextAnswer());
                break;
        }

        return answer;
    }

    @Transactional(readOnly = true)
    public Page<SurveyResponseDto> getAllSurveys(Pageable pageable, Long userId) {
        Page<Survey> surveys = surveyRepository.findAllByIsActiveTrueOrderByCreatedAtDesc(pageable);
        return surveys.map(survey -> surveyMapper.toResponseDto(survey, userId));
    }

    @Transactional(readOnly = true)
    public Page<SurveyResponseDto> getUserCreatedSurveys(Long userId, Pageable pageable) {
        Page<Survey> surveys = surveyRepository.findAllByCreatorIdOrderByCreatedAtDesc(userId, pageable);
        return surveys.map(survey -> surveyMapper.toResponseDto(survey, userId));
    }

    @Transactional(readOnly = true)
    public SurveyResponseDto getSurveyById(Long surveyId, Long userId) {
        Survey survey = surveyRepository.findById(surveyId)
                .orElseThrow(() -> new RuntimeException("Survey not found"));
        return surveyMapper.toResponseDto(survey, userId);
    }

    @Transactional(readOnly = true)
    public SurveyStatsResponseDto getSurveyStats(Long surveyId) {
        Survey survey = surveyRepository.findById(surveyId)
                .orElseThrow(() -> new RuntimeException("Survey not found"));
        return surveyMapper.toStatsDto(survey);
    }

    @Transactional(readOnly = true)
    public Page<SurveySubmissionResponseDto> getSurveySubmissions(Long surveyId, Pageable pageable, Long requesterId) {
        Survey survey = surveyRepository.findById(surveyId)
                .orElseThrow(() -> new RuntimeException("Survey not found"));

        // Only survey creator can view all submissions
        if (!survey.getCreator().getId().equals(requesterId)) {
            throw new RuntimeException("User is not authorized to view survey submissions");
        }

        Page<SurveySubmission> submissions = surveySubmissionRepository.findAllBySurveyIdOrderByCreatedAtDesc(surveyId, pageable);
        return submissions.map(surveyMapper::toSubmissionResponseDto);
    }

    @Transactional(readOnly = true)
    public SurveySubmissionResponseDto getUserSubmission(Long surveyId, Long userId) {
        SurveySubmission submission = surveySubmissionRepository.findBySurveyIdAndUserId(surveyId, userId)
                .orElseThrow(() -> new RuntimeException("Submission not found"));
        return surveyMapper.toSubmissionResponseDto(submission);
    }

    @Transactional
    public void deleteSurvey(Long surveyId, Long userId) {
        Survey survey = surveyRepository.findById(surveyId)
                .orElseThrow(() -> new RuntimeException("Survey not found"));

        if (!survey.getCreator().getId().equals(userId)) {
            throw new RuntimeException("User is not authorized to delete this survey");
        }

        surveyRepository.delete(survey);
    }

    @Transactional
    public void toggleSurveyStatus(Long surveyId, Long userId) {
        Survey survey = surveyRepository.findById(surveyId)
                .orElseThrow(() -> new RuntimeException("Survey not found"));

        if (!survey.getCreator().getId().equals(userId)) {
            throw new RuntimeException("User is not authorized to toggle this survey status");
        }

        survey.setIsActive(!survey.getIsActive());
        surveyRepository.save(survey);
    }

    @Transactional
    public SurveySubmissionResponseDto saveDraftSubmission(SurveySubmissionRequestDto request, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Survey survey = surveyRepository.findById(request.getSurveyId())
                .orElseThrow(() -> new RuntimeException("Survey not found"));

        SurveySubmission submission = surveySubmissionRepository.findBySurveyIdAndUserId(survey.getId(), userId)
                .orElse(null);

        if (submission == null) {
            submission = new SurveySubmission();
            submission.setSurvey(survey);
            submission.setUser(user);
            submission.setIsCompleted(false);
            submission = surveySubmissionRepository.save(submission);
        } else if (submission.getIsCompleted()) {
            throw new RuntimeException("Cannot modify completed submission");
        }

        // Delete existing answers for this submission
        surveyAnswerRepository.deleteBySubmissionId(submission.getId());

        // Create final reference for lambda
        final SurveySubmission finalSubmission = submission;

        // Create new answers
        List<SurveyAnswer> answers = request.getAnswers().stream()
                .map(answerRequest -> createSurveyAnswer(answerRequest, finalSubmission))
                .toList();

        surveyAnswerRepository.saveAll(answers);
        finalSubmission.setAnswers(answers);

        return surveyMapper.toSubmissionResponseDto(finalSubmission);

    }
}
