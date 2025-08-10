package com.genoyves.ces.entity;

import com.genoyves.ces.enums.Language;
import com.genoyves.ces.enums.PostType;
import com.genoyves.ces.enums.Status;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private List<Attachment> attachments = new ArrayList<>();

    // Comments on this response
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id")
    private List<Comment> comments = new ArrayList<>();

    // Upvotes for this response
    @ManyToMany
    @JoinTable(
            name = "response_upvotes",
            joinColumns = @JoinColumn(name = "response_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> upvotes = new HashSet<>();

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