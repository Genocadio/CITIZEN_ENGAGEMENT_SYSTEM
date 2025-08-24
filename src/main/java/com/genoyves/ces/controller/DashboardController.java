package com.genoyves.ces.controller;

import com.genoyves.ces.entity.User;
import com.genoyves.ces.service.LeaderMetricsService;
import com.genoyves.ces.service.LeaderMetricsService.LeaderDashboardMetrics;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final LeaderMetricsService leaderMetricsService;



    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User currentUser = (User) authentication.getPrincipal();
            return currentUser.getId();
        }

        throw new RuntimeException("No authenticated user found");
    }
    @GetMapping("/leader")
    public ResponseEntity<Map<String, Object>> getLeaderDashboard() {
        Long userId = getCurrentUserId();
        try {
            LeaderDashboardMetrics metrics = leaderMetricsService.getLeaderMetrics(userId);
            Map<String, Object> performance = leaderMetricsService.getLeaderPerformanceOverview(userId);

            Map<String, Object> dashboard = Map.of(
                    "leaderInfo", Map.of(
                            "id", metrics.getLeaderId(),
                            "name", metrics.getLeaderName()
                    ),
                    "issueMetrics", Map.of(
                            "totalAssigned", metrics.getIssueMetrics().getTotalAssigned(),
                            "resolved", metrics.getIssueMetrics().getResolved(),
                            "inProgress", metrics.getIssueMetrics().getInProgress(),
                            "pending", metrics.getIssueMetrics().getPending(),
                            "escalated", metrics.getIssueMetrics().getEscalated(),
                            "resolutionRate", metrics.getIssueMetrics().getResolutionRate()
                    ),
                    "topicMetrics", Map.of(
                            "created", metrics.getTopicMetrics().getCreated(),
                            "participating", metrics.getTopicMetrics().getParticipating(),
                            "following", metrics.getTopicMetrics().getFollowing(),
                            "totalUpvotesReceived", metrics.getTopicMetrics().getTotalUpvotesReceived()
                    ),
                    "announcementMetrics", Map.of(
                            "created", metrics.getAnnouncementMetrics().getCreated(),
                            "totalViews", metrics.getAnnouncementMetrics().getTotalViews(),
                            "averageViews", metrics.getAnnouncementMetrics().getAverageViews(),
                            "active", metrics.getAnnouncementMetrics().getActive()
                    ),
                    "responseMetrics", Map.of(
                            "totalGiven", metrics.getResponseMetrics().getTotalGiven(),
                            "recentResponses", metrics.getResponseMetrics().getRecentResponses(),
                            "averageResponseTimeHours", metrics.getResponseMetrics().getAverageResponseTimeHours()
                    ),
                    "performanceScores", performance
            );

            return ResponseEntity.ok(dashboard);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}