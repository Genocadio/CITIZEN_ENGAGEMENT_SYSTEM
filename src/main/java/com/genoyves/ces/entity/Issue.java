package com.genoyves.ces.entity;

import com.genoyves.ces.enums.IssueStatus;
import com.genoyves.ces.enums.IssueType;
import com.genoyves.ces.enums.Language;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Where;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "issues")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Issue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    private Language language;

    @Enumerated(EnumType.STRING)
    @Column(name = "issue_type")
    private IssueType issueType;

    @Enumerated(EnumType.STRING)
    @Column(name = "issue_status")
    private IssueStatus issueStatus = IssueStatus.RECEIVED;

    @Column(name = "last_status_update_time")
    private LocalDateTime lastStatusUpdateTime;

    @Column(name = "escalation_time")
    private LocalDateTime escalationTime;

    @Column(name = "ticket_id", unique = true)
    private String ticketId;

    private String category;

    @Column(name = "is_private")
    private Boolean isPrivate = false;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "post_id")
    @Where(clause = "post_type = 'ISSUE'")
    private List<Response> responses = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "created_by")
    private User createdBy;

    @ManyToOne
    @JoinColumn(name = "assigned_to")
    private User assignedTo;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "location_id")
    private Location location;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    @Where(clause = "parent_type = 'ISSUE'")
    private List<Attachment> attachments = new ArrayList<>();

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "post_id")
    @Where(clause = "post_type = 'ISSUE'")
    private List<Comment> comments = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "issue_links",
            joinColumns = @JoinColumn(name = "issue_id"),
            inverseJoinColumns = @JoinColumn(name = "linked_issue_id")
    )
    private Set<Issue> linkedIssues = new HashSet<>();

    @ManyToOne
    @JoinColumn(name = "parent_issue_id")
    private Issue parentIssue;

    @OneToMany(mappedBy = "parentIssue", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Issue> childIssues = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "issue_likes",
            joinColumns = @JoinColumn(name = "issue_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> likes = new HashSet<>();

    @ManyToMany
    @JoinTable(
            name = "issue_followers",
            joinColumns = @JoinColumn(name = "issue_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> followers = new HashSet<>();

    // Custom setter for issueStatus to automatically update timestamps
    public void setIssueStatus(IssueStatus issueStatus) {
        this.issueStatus = issueStatus;
        this.lastStatusUpdateTime = LocalDateTime.now();

        // Set escalation time when status changes to ESCALATED
        if (issueStatus == IssueStatus.ESCALATED && this.escalationTime == null) {
            this.escalationTime = LocalDateTime.now();
        }

        // Update escalation time for any status changes after escalation has occurred
        if (this.escalationTime != null && issueStatus != IssueStatus.ESCALATED) {
            this.escalationTime = LocalDateTime.now();
        }
    }

    @PrePersist
    protected void onCreate() {
        this.lastStatusUpdateTime = LocalDateTime.now();
    }
}