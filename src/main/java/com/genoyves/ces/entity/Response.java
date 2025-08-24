package com.genoyves.ces.entity;

import com.genoyves.ces.enums.Language;
import com.genoyves.ces.enums.PostType;
import com.genoyves.ces.enums.Status;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.Where;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "responses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Response {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // The type of post this response belongs to (ISSUE, COMMENT, RESPONSE)
    @Enumerated(EnumType.STRING)
    @Column(name = "post_type", nullable = false)
    private PostType postType;

    // The ID of the post this response belongs to
    @Column(name = "post_id", nullable = false)
    private Long postId;

    // The user who made the response (leader, admin, etc.)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responder_id", nullable = false)
    private User responder;

    // Response text in chosen language
    @Column(columnDefinition = "TEXT")
    private String message;

    // Language of the response (Enum for ENGLISH, FRENCH, etc.)
    @Enumerated(EnumType.STRING)
    private Language language;

    // Visibility of the response
    @Column(name = "is_public", nullable = false)
    private boolean isPublic = true;

    // Attachments for this response
    @OneToMany(mappedBy = "parentId", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Where(clause = "parent_type = 'RESPONSE'")
    private List<Attachment> attachments = new ArrayList<>();

    // FIXED: Remove @JoinColumn to avoid foreign key constraint issues
    @OneToMany(mappedBy = "postId", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Where(clause = "post_type = 'RESPONSE'")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Comment> comments = new ArrayList<>();

    // Upvotes for this response
    @ManyToMany
    @JoinTable(
            name = "response_upvotes",
            joinColumns = @JoinColumn(name = "response_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> upvotes = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_response_id")
    private Response parent;

    // Child responses
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Response> children = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "response_ratings", joinColumns = @JoinColumn(name = "response_id"))
    @MapKeyJoinColumn(name = "user_id")
    @Column(name = "rating")
    private Map<User, Integer> ratings = new HashMap<>();

    @Column(name = "feedback_comment", columnDefinition = "TEXT")
    private String feedbackcomment;

    public double getAverageRating() {
        if (ratings == null || ratings.isEmpty()) {
            return 0.0;
        }
        return ratings.values().stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);
    }

    // Downvotes for this response
    @ManyToMany
    @JoinTable(
            name = "response_downvotes",
            joinColumns = @JoinColumn(name = "response_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> downvotes = new HashSet<>();

    // Time the response was created
    private LocalDateTime createdAt;

    // Optional: Status after response (e.g., RESOLVED, IN_PROGRESS)
    @Enumerated(EnumType.STRING)
    private Status status;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
}