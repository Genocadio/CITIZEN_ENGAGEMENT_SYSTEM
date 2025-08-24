package com.genoyves.ces.service;

import com.genoyves.ces.entity.User;
import com.genoyves.ces.enums.IssueStatus;
import com.genoyves.ces.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LeaderMetricsService {

    private final IssueRepository issueRepository;
    private final TopicRepository topicRepository;
    private final AnnouncementRepository announcementRepository;
    private final ResponseRepository responseRepository;
    private final UserRepository userRepository;

    public LeaderDashboardMetrics getLeaderMetrics(Long leaderId) {
        User leader = userRepository.findById(leaderId)
                .orElseThrow(() -> new RuntimeException("Leader not found"));

        return LeaderDashboardMetrics.builder()
                .leaderId(leaderId)
                .leaderName(leader.getFirstName() + " " + leader.getLastName())
                .issueMetrics(getIssueMetrics(leaderId))
                .topicMetrics(getTopicMetrics(leaderId))
                .announcementMetrics(getAnnouncementMetrics(leaderId))
                .responseMetrics(getResponseMetrics(leaderId))
                .build();
    }

    private IssueMetrics getIssueMetrics(Long leaderId) {
        // Issues assigned to the leader
        long assignedIssues = issueRepository.countByAssignedToId(leaderId);

        // Issues resolved by the leader
        long resolvedIssues = issueRepository.countByAssignedToIdAndIssueStatus(leaderId, IssueStatus.RESOLVED);

        // Issues in progress assigned to leader
        long inProgressIssues = issueRepository.countByAssignedToIdAndIssueStatus(leaderId, IssueStatus.IN_PROGRESS);

        // Issues pending assigned to leader
        long pendingIssues = issueRepository.countByAssignedToIdAndIssueStatus(leaderId, IssueStatus.RECEIVED);

        // Total issues created by leader (if leader also creates issues)
        long createdIssues = issueRepository.countByCreatedById(leaderId);

        // Issues escalated by leader
        long escalatedIssues = issueRepository.countByAssignedToIdAndIssueStatus(leaderId, IssueStatus.ESCALATED);

        // Resolution rate calculation
        double resolutionRate = assignedIssues > 0 ?
                (double) resolvedIssues / assignedIssues * 100 : 0.0;

        return IssueMetrics.builder()
                .totalAssigned(assignedIssues)
                .resolved(resolvedIssues)
                .inProgress(inProgressIssues)
                .pending(pendingIssues)
                .created(createdIssues)
                .escalated(escalatedIssues)
                .resolutionRate(resolutionRate)
                .build();
    }

    private TopicMetrics getTopicMetrics(Long leaderId) {
        // Topics created by leader
        long createdTopics = topicRepository.countByCreatedById(leaderId);

        // Topics where leader is participating (has replies)
        long participatingTopics = topicRepository.countTopicsWithRepliesByUser(leaderId);

        // Topics followed by leader
        long followedTopics = topicRepository.countTopicsFollowedByUser(leaderId);

        // Total upvotes received on leader's topics
        long totalUpvotes = topicRepository.countUpvotesForUserTopics(leaderId);

        return TopicMetrics.builder()
                .created(createdTopics)
                .participating(participatingTopics)
                .following(followedTopics)
                .totalUpvotesReceived(totalUpvotes)
                .build();
    }

    private AnnouncementMetrics getAnnouncementMetrics(Long leaderId) {
        // Announcements created by leader (assuming leaders can create announcements)
        long createdAnnouncements = announcementRepository.countByCreatedById(leaderId);

        // Total views on leader's announcements
        long totalViews = announcementRepository.countTotalViewsForUserAnnouncements(leaderId);

        // Active announcements by leader
        LocalDateTime now = LocalDateTime.now();
        long activeAnnouncements = announcementRepository.countActiveAnnouncementsByUser(leaderId, now);

        // Average views per announcement
        double averageViews = createdAnnouncements > 0 ?
                (double) totalViews / createdAnnouncements : 0.0;

        return AnnouncementMetrics.builder()
                .created(createdAnnouncements)
                .totalViews(totalViews)
                .active(activeAnnouncements)
                .averageViews(averageViews)
                .build();
    }

    private ResponseMetrics getResponseMetrics(Long leaderId) {
        // Total responses given by leader
        long totalResponses = responseRepository.countByResponderId(leaderId);

        // Recent responses (last 30 days)
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        long recentResponses = responseRepository.countByResponderIdAndCreatedAtAfter(leaderId, thirtyDaysAgo);

        // Average response time (if tracked)
        Double averageResponseTime = responseRepository.calculateAverageResponseTimeByUser(leaderId);

        return ResponseMetrics.builder()
                .totalGiven(totalResponses)
                .recentResponses(recentResponses)
                .averageResponseTimeHours(averageResponseTime != null ? averageResponseTime : 0.0)
                .build();
    }

    public Map<String, Object> getLeaderPerformanceOverview(Long leaderId) {
        LeaderDashboardMetrics metrics = getLeaderMetrics(leaderId);
        Map<String, Object> overview = new HashMap<>();

        overview.put("performanceScore", calculatePerformanceScore(metrics));
        overview.put("efficiency", calculateEfficiencyScore(metrics));
        overview.put("engagement", calculateEngagementScore(metrics));
        overview.put("responsiveness", calculateResponsivenessScore(metrics));

        return overview;
    }

    private double calculatePerformanceScore(LeaderDashboardMetrics metrics) {
        // Simple performance score based on resolution rate and activity
        double resolutionWeight = 0.4;
        double activityWeight = 0.3;
        double engagementWeight = 0.3;

        double resolutionScore = Math.min(metrics.getIssueMetrics().getResolutionRate(), 100.0);
        double activityScore = Math.min((metrics.getResponseMetrics().getTotalGiven() * 2), 100.0);
        double engagementScore = Math.min((metrics.getTopicMetrics().getParticipating() * 5), 100.0);

        return (resolutionScore * resolutionWeight +
                activityScore * activityWeight +
                engagementScore * engagementWeight);
    }

    private double calculateEfficiencyScore(LeaderDashboardMetrics metrics) {
        // Based on resolution rate and response time
        double resolutionRate = metrics.getIssueMetrics().getResolutionRate();
        double responseTime = metrics.getResponseMetrics().getAverageResponseTimeHours();

        // Lower response time is better (inverse relationship)
        double responseTimeScore = responseTime > 0 ? Math.max(0, 100 - responseTime) : 50;

        return (resolutionRate * 0.6 + responseTimeScore * 0.4);
    }

    private double calculateEngagementScore(LeaderDashboardMetrics metrics) {
        // Based on topic participation and announcement engagement
        long topicParticipation = metrics.getTopicMetrics().getParticipating();
        double avgAnnouncementViews = metrics.getAnnouncementMetrics().getAverageViews();

        double participationScore = Math.min(topicParticipation * 10, 100);
        double viewsScore = Math.min(avgAnnouncementViews / 10, 100);

        return (participationScore * 0.5 + viewsScore * 0.5);
    }

    private double calculateResponsivenessScore(LeaderDashboardMetrics metrics) {
        // Based on recent activity and response frequency
        long recentResponses = metrics.getResponseMetrics().getRecentResponses();
        double avgResponseTime = metrics.getResponseMetrics().getAverageResponseTimeHours();

        double activityScore = Math.min(recentResponses * 5, 100);
        double timeScore = avgResponseTime > 0 ? Math.max(0, 100 - avgResponseTime * 2) : 50;

        return (activityScore * 0.6 + timeScore * 0.4);
    }

    // Inner classes for structured response
    @lombok.Data
    @lombok.Builder
    public static class LeaderDashboardMetrics {
        private Long leaderId;
        private String leaderName;
        private IssueMetrics issueMetrics;
        private TopicMetrics topicMetrics;
        private AnnouncementMetrics announcementMetrics;
        private ResponseMetrics responseMetrics;
    }

    @lombok.Data
    @lombok.Builder
    public static class IssueMetrics {
        private long totalAssigned;
        private long resolved;
        private long inProgress;
        private long pending;
        private long created;
        private long escalated;
        private double resolutionRate;
    }

    @lombok.Data
    @lombok.Builder
    public static class TopicMetrics {
        private long created;
        private long participating;
        private long following;
        private long totalUpvotesReceived;
    }

    @lombok.Data
    @lombok.Builder
    public static class AnnouncementMetrics {
        private long created;
        private long totalViews;
        private long active;
        private double averageViews;
    }

    @lombok.Data
    @lombok.Builder
    public static class ResponseMetrics {
        private long totalGiven;
        private long recentResponses;
        private double averageResponseTimeHours;
    }
}