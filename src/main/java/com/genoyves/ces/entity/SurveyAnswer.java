package com.genoyves.ces.entity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "survey_answers")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SurveyAnswer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submission_id", nullable = false)
    private SurveySubmission submission;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private SurveyQuestion question;

    // For single choice questions
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "selected_option_id")
    private QuestionOption selectedOption;

    // For multiple choice questions (JSON array of option IDs)
    @Column(name = "selected_options", columnDefinition = "TEXT")
    private String selectedOptions;

    // For text input questions
    @Column(name = "text_answer", columnDefinition = "TEXT")
    private String textAnswer;

    @CreationTimestamp
    @Column(name = "answered_at")
    private LocalDateTime answeredAt;
}
