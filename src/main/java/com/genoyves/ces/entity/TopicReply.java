package com.genoyves.ces.entity;

import com.genoyves.ces.enums.Language;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "topic_replies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TopicReply {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @ElementCollection
    @CollectionTable(name = "reply_tags", joinColumns = @JoinColumn(name = "reply_id"))
    @Column(name = "tag")
    private List<String> tags;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Language language;

    // Reference to the original topic
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "topic_id", nullable = false)
    private Topic topic;

    // Self-referencing for nested replies
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_reply_id")
    private TopicReply parentReply;

    @OneToMany(mappedBy = "parentReply", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TopicReply> childReplies;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "reply_upvotes",
            joinColumns = @JoinColumn(name = "reply_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> upvotes;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "reply_downvotes",
            joinColumns = @JoinColumn(name = "reply_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> downvotes;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    // Helper method to check if this is a direct reply to topic
    public boolean isTopLevelReply() {
        return parentReply == null;
    }

    // Helper method to get the depth of nested replies
    public int getReplyDepth() {
        int depth = 0;
        TopicReply current = this.parentReply;
        while (current != null) {
            depth++;
            current = current.getParentReply();
        }
        return depth;
    }

    // Helper method to get attachments using your existing structure
    @Transient
    public List<Attachment> getAttachments() {
        // This would be populated via a service or repository query
        // where parentId = this.id and parentType = TOPIC_REPLY
        return null; // Placeholder - implement in service layer
    }
}