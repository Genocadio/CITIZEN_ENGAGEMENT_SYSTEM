package com.genoyves.ces.service;

import com.genoyves.ces.entity.Issue;
import com.genoyves.ces.entity.User;
import com.genoyves.ces.entity.Location;
import com.genoyves.ces.entity.Coordinate;
import com.genoyves.ces.entity.Response;
import com.genoyves.ces.enums.IssueStatus;
import com.genoyves.ces.enums.PostType;
import com.genoyves.ces.enums.Role;
import com.genoyves.ces.repository.IssueRepository;
import com.genoyves.ces.repository.UserRepository;
import com.genoyves.ces.repository.ResponseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.StringWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IssueExportService {

    private final IssueRepository issueRepository;
    private final UserRepository userRepository;
    private final ResponseRepository responseRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public String exportIssuesToCsv() {
        List<Issue> issues = issueRepository.findAll();
        return generateCsvContent(issues);
    }

    public String exportIssuesToCsvByLocation(Long locationId) {
        List<Issue> issues = issueRepository.findByLocationId(locationId);
        return generateCsvContent(issues);
    }

    public String exportIssuesToCsvByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        List<Issue> issues = issueRepository.findByCreatedAtBetween(startDate, endDate);
        return generateCsvContent(issues);
    }

    private String generateCsvContent(List<Issue> issues) {
        StringWriter writer = new StringWriter();

        // CSV Header
        writer.append("issue_id,district,sector,cell,leaders,date_reported,date_resolved,")
                .append("assigned_department,assigned_level,description,status,escalated,is_overdue,")
                .append("feedback_rating,feedback_comment,latitude,longitude,priority\n");

        for (Issue issue : issues) {
            writer.append(buildCsvRow(issue)).append("\n");
        }

        return writer.toString();
    }

    private String buildCsvRow(Issue issue) {
        StringBuilder row = new StringBuilder();

        // issue_id
        row.append(escapeAndQuote(issue.getTicketId() != null ? issue.getTicketId() : issue.getId().toString())).append(",");

        // Location data (district, sector, cell)
        Location location = issue.getLocation();
        if (location != null) {
            row.append(escapeAndQuote(location.getDistrict())).append(",");
            row.append(escapeAndQuote(location.getSector())).append(",");
            row.append(escapeAndQuote(location.getCell())).append(",");
        } else {
            row.append(",,,"); // Empty district, sector, cell
        }

        // leaders - Get leaders from the location
        String leaders = getLeadersForIssue(issue);
        row.append(escapeAndQuote(leaders)).append(",");

        // date_reported
        row.append(escapeAndQuote(issue.getCreatedAt().format(DATE_FORMATTER))).append(",");

        // date_resolved
        String dateResolved = getDateResolved(issue);
        row.append(escapeAndQuote(dateResolved)).append(",");

        // assigned_department - This could be derived from assigned user's role or department
        String assignedDepartment = getAssignedDepartment(issue);
        row.append(escapeAndQuote(assignedDepartment)).append(",");

        // assigned_level
        String assignedLevel = issue.getLevel() != null ? issue.getLevel().toString() : "";
        row.append(escapeAndQuote(assignedLevel)).append(",");

        // description
        row.append(escapeAndQuote(issue.getDescription())).append(",");

        // status
        row.append(escapeAndQuote(issue.getIssueStatus().toString())).append(",");

        // escalated
        boolean isEscalated = issue.getIssueStatus() == IssueStatus.ESCALATED || issue.getEscalationTime() != null;
        row.append(isEscalated ? "true" : "false").append(",");

        // is_overdue
        boolean isOverdue = isIssueOverdue(issue);
        row.append(isOverdue ? "true" : "false").append(",");

        // feedback_rating and feedback_comment from latest response
        String[] feedbackData = getLatestFeedbackData(issue);
        row.append(escapeAndQuote(feedbackData[0])).append(","); // feedback_rating
        row.append(escapeAndQuote(feedbackData[1])).append(","); // feedback_comment

        // latitude, longitude
        String[] coordinates = getCoordinates(issue);
        row.append(escapeAndQuote(coordinates[0])).append(",");
        row.append(escapeAndQuote(coordinates[1])).append(",");

        // priority (urgency)
        String priority = issue.getUrgency() != null ? issue.getUrgency().toString() : "";
        row.append(escapeAndQuote(priority));

        return row.toString();
    }

    private String getLeadersForIssue(Issue issue) {
        if (issue.getLocation() == null) {
            return "";
        }

        // Find leaders in the same location with leadership roles
        List<User> leaders = userRepository.findAll().stream()
                .filter(user -> user.getLocation() != null &&
                        user.getLocation().getId().equals(issue.getLocation().getId()) &&
                        isLeaderRole(user.getRole()))
                .toList();

        return leaders.stream()
                .map(user -> user.getFirstName() + " " + user.getLastName())
                .collect(Collectors.joining("; "));
    }

    private boolean isLeaderRole(Role role) {
        // Adjust these based on your actual leadership roles
        return role == Role.ADMIN ||
                role == Role.DISTRICT_LEADER ||
                role == Role.CELL_LEADER ||
                role == Role.SECTOR_LEADER;
    }

    private String getDateResolved(Issue issue) {
        if (issue.getIssueStatus() == IssueStatus.RESOLVED) {
            // If you have a specific resolved date field, use it
            // Otherwise, use lastStatusUpdateTime as approximation
            return issue.getLastStatusUpdateTime() != null ?
                    issue.getLastStatusUpdateTime().format(DATE_FORMATTER) : "";
        }
        return "";
    }

    private String getAssignedDepartment(Issue issue) {
        if (issue.getAssignedTo() != null) {
            // You might want to add a department field to User entity
            // For now, using role as department
            return issue.getAssignedTo().getRole().toString();
        }
        return "";
    }

    private boolean isIssueOverdue(Issue issue) {
        if (issue.getIssueStatus() == IssueStatus.OVERDUE) {
            return true;
        }

        // Check if issue is older than 14 days and not resolved
        if (issue.getIssueStatus() != IssueStatus.RESOLVED &&
                issue.getIssueStatus() != IssueStatus.CLOSED) {
            LocalDateTime fourteenDaysAgo = LocalDateTime.now().minusDays(14);
            return issue.getCreatedAt().isBefore(fourteenDaysAgo);
        }

        return false;
    }

    private String[] getLatestFeedbackData(Issue issue) {
        // Get the most recent response for this issue
        List<Response> responses = responseRepository.findByPostIdAndPostTypeOrderByCreatedAtDesc(
                issue.getId(), PostType.ISSUE);

        if (responses.isEmpty()) {
            return new String[]{"", ""}; // No feedback data available
        }

        Response latestResponse = responses.get(0); // Most recent response

        // Get average rating
        String averageRating = "";
        if (latestResponse.getRatings() != null && !latestResponse.getRatings().isEmpty()) {
            double avgRating = latestResponse.getAverageRating();
            averageRating = String.format("%.2f", avgRating);
        }

        // Get feedback comment
        String feedbackComment = latestResponse.getFeedbackcomment() != null ?
                latestResponse.getFeedbackcomment() : "";

        return new String[]{averageRating, feedbackComment};
    }

    private String[] getCoordinates(Issue issue) {
        if (issue.getLocation() != null &&
                issue.getLocation().getCoordinates() != null &&
                !issue.getLocation().getCoordinates().isEmpty()) {

            Coordinate coordinate = issue.getLocation().getCoordinates().get(0);
            return new String[]{
                    coordinate.getLatitude() != null ? coordinate.getLatitude().toString() : "",
                    coordinate.getLongitude() != null ? coordinate.getLongitude().toString() : ""
            };
        }
        return new String[]{"", ""};
    }

    private String escapeAndQuote(String value) {
        if (value == null) {
            return "";
        }

        // Escape quotes by doubling them and wrap in quotes if contains comma, quote, or newline
        String escaped = value.replace("\"", "\"\"");
        if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n") || escaped.contains("\r")) {
            return "\"" + escaped + "\"";
        }
        return escaped;
    }
}