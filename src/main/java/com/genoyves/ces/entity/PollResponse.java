package com.genoyves.ces.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "poll_responses")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PollResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "poll_id", nullable = false)
    private Poll poll;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "selected_option_id", nullable = false)
    private PollOption selectedOption;

    @CreationTimestamp
    @Column(name = "responded_at")
    private LocalDateTime respondedAt;

    @Table(uniqueConstraints = {
            @UniqueConstraint(columnNames = {"poll_id", "user_id"})
    })
    public static class PollResponseConstraints {}
}

