package com.genoyves.ces.entity;

import com.genoyves.ces.enums.Language;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.Where;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "announcements")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private Language language;

    // Tracks which users viewed the announcement
    @ManyToMany
    @JoinTable(
            name = "announcement_views",
            joinColumns = @JoinColumn(name = "announcement_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> viewers = new HashSet<>();

    // Attachments relationship
    @OneToMany(mappedBy = "parentId", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @Where(clause = "parent_type = 'ANNOUNCEMENT'")
    private Set<Attachment> attachments = new HashSet<>();

    // Audit timestamps
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @ManyToOne
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;


    @Column(nullable = false)
    private LocalDateTime endTime;

    // Helper method to check if active
    public boolean isActive() {
        LocalDateTime now = LocalDateTime.now();
        return now.isAfter(createdAt) && now.isBefore(endTime);
    }
}