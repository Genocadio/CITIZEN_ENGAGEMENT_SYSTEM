package com.genoyves.ces.entity;

import com.genoyves.ces.enums.Language;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "topics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Topic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;

    @ElementCollection
    @CollectionTable(name = "topic_tags", joinColumns = @JoinColumn(name = "topic_id"))
    @Column(name = "tag")
    private List<String> tags;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_id", nullable = false)
    private User createdBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Language language;

    // Helper methods for regional focus management
    // Regional focus using Location entity
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "focus_location_id")
    private Location focusLocation;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "topic_upvotes",
            joinColumns = @JoinColumn(name = "topic_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> upvotes;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "topic_downvotes",
            joinColumns = @JoinColumn(name = "topic_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> downvotes;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "topic_followers",
            joinColumns = @JoinColumn(name = "topic_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> followers;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "topic_tagged_users",
            joinColumns = @JoinColumn(name = "topic_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<User> taggedUsers;

    @OneToMany(mappedBy = "topic", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<TopicReply> replies;

    // Helper method to get only top-level replies (not nested ones)
    public List<TopicReply> getTopLevelReplies() {
        if (replies == null) {
            return List.of();
        }
        return replies.stream()
                .filter(TopicReply::isTopLevelReply)
                .toList();
    }

    // Helper method to get total reply count including nested replies
    public long getTotalReplyCount() {
        if (replies == null) {
            return 0;
        }
        return replies.stream()
                .mapToLong(reply -> 1 + countNestedReplies(reply))
                .sum();
    }

    private long countNestedReplies(TopicReply reply) {
        if (reply.getChildReplies() == null || reply.getChildReplies().isEmpty()) {
            return 0;
        }
        return reply.getChildReplies().stream()
                .mapToLong(childReply -> 1 + countNestedReplies(childReply))
                .sum();
    }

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

    public void clearRegionalFocus() {
        this.focusLocation = null;
    }

    public boolean hasRegionalFocus() {
        return focusLocation != null;
    }

    public String getFocusLevel() {
        if (focusLocation == null) {
            return "NONE";
        }

        if (focusLocation.getVillage() != null && !focusLocation.getVillage().trim().isEmpty()) {
            return "VILLAGE";
        } else if (focusLocation.getCell() != null && !focusLocation.getCell().trim().isEmpty()) {
            return "CELL";
        } else {
            return "SECTOR";
        }
    }

    public String getFocusDistrict() {
        return focusLocation != null ? focusLocation.getDistrict() : null;
    }

    public String getFocusSector() {
        return focusLocation != null ? focusLocation.getSector() : null;
    }

    public String getFocusCell() {
        return focusLocation != null ? focusLocation.getCell() : null;
    }

    public String getFocusVillage() {
        return focusLocation != null ? focusLocation.getVillage() : null;
    }

    // Helper method to get attachments using your existing structure
    @Transient
    public List<Attachment> getAttachments() {
        // This would be populated via a service or repository query
        // where parentId = this.id and parentType = TOPIC
        return null; // Placeholder - implement in service layer
    }
}