# Email Setup for Issue Notifications

This document explains how to configure and use the email notification system for the Citizen Engagement System (CES).

## Overview

The system now automatically sends email notifications to users when:
1. **Issue Creation**: A new issue is created (shows ticket ID for tracking)
2. **Issue Status Updates**: When issue status changes (escalated, resolved, closed, etc.)
3. **Issue Responses**: When a leader/admin responds to an issue

## ⚠️ Important Note: Email Provider Migration

**Why the change from Outlook to Gmail?**

Microsoft has **disabled basic authentication** for all Outlook accounts as a security measure. This means:
- ❌ Username + password authentication no longer works
- ❌ App passwords are not supported for SMTP
- ✅ OAuth 2.0 is required (complex to implement)
- ✅ Gmail still supports App Passwords (easier)

**Recommendation**: Use Gmail with App Password for simplicity and reliability.

## Email Configuration

### 1. Environment Variables

Set the following environment variables for your Gmail account:

```bash
export GMAIL_EMAIL="your-email@gmail.com"
export GMAIL_APP_PASSWORD="your-app-password"
```

**Important**: Use an App Password, not your regular Gmail password. To generate an App Password:
1. Go to your Google Account settings
2. Navigate to Security > 2-Step Verification
3. Generate an App Password for this application
4. Select "Mail" as the app type

### 2. Application Properties

The email configuration is already set in `application.yml`:

```yaml
spring:
  mail:
    host: smtp.gmail.com
    port: 587
    username: ${GMAIL_EMAIL:your-email@gmail.com}
    password: ${GMAIL_APP_PASSWORD:your-app-password}
    from: ${GMAIL_EMAIL:your-email@gmail.com}
    properties:
      mail:
        smtp:
          auth: true
          starttls:
            enable: true
            required: true
```

### 3. Alternative Configuration

You can also override these settings by adding them to your environment-specific profile files or by setting them directly in the application properties.

## Email Templates

The system supports three languages with intelligent fallback:
- **English** (default fallback)
- **French** (FRENCH)
- **Kinyarwanda** (KINYARWANDA)

### Language Priority Logic
The system automatically determines the email language using this priority:
1. **Issue Language** - If the issue has a specific language set
2. **User Language** - If the user has a preferred language set
3. **English** - Default fallback if neither is specified

This ensures that emails are always sent in the most appropriate language, preventing null pointer exceptions.

### Issue Creation Email
- Subject: "Your issue has been created - Ticket created"
- Includes: Issue title, description, ticket ID, status, and creation date
- Language: Based on the issue language

### Issue Status Update Email
- Subject: "Your issue status has been updated"
- Includes: Issue details, new status, and status-specific message
- Language: Based on the user's preferred language

### Issue Response Email
- Subject: "Response to your issue"
- Includes: Issue details and the response message
- Language: Based on the issue language

## How It Works

### 🚀 **Asynchronous Email Processing**
The system now processes emails asynchronously to prevent blocking the main thread:

```java
@Async("emailTaskExecutor")
public CompletableFuture<EmailResponseDto> sendIssueCreationEmail(Issue issue, User user) {
    // Email processing happens in background thread
    // Main thread continues immediately
}
```

**Benefits:**
- ✅ **Non-blocking**: Main thread continues without waiting for email
- ✅ **Better Performance**: Faster response times for API calls
- ✅ **Scalable**: Dedicated thread pool for email processing
- ✅ **Error Handling**: Graceful fallback if email fails
- ✅ **Monitoring**: Logs success/failure without affecting user experience

### Language Safety
The system now includes robust null safety for language handling:
```java
/**
 * Determine the language to use for email communication.
 * Priority: Issue language > User language > English (default)
 */
private Language determineLanguage(Language issueLanguage, Language userLanguage) {
    if (issueLanguage != null) {
        return issueLanguage;
    }
    if (userLanguage != null) {
        return userLanguage;
    }
    log.info("No language specified for issue or user, defaulting to English");
    return Language.ENGLISH;
}
```

### 1. Issue Creation
When a user creates an issue:
```java
// In IssueService.createIssue()
User creator = userRepository.findById(currentUserId).orElse(null);
if (creator != null) {
    // Email is sent asynchronously - doesn't block the response
    emailService.sendIssueCreationEmail(savedIssue, creator)
            .thenAccept(result -> {
                if (result != null && result.getStatus() == EmailStatus.FAILED) {
                    log.warn("Failed to send email: {}", result.getMessage());
                }
            })
            .exceptionally(throwable -> {
                log.error("Error sending email: {}", throwable.getMessage());
                return null;
            });
}
```

### 2. Status Updates
When issue status changes:
```java
// In IssueService.updateIssueStatus()
if (savedIssue.getCreatedBy() != null) {
    emailService.sendIssueStatusUpdateEmail(savedIssue, savedIssue.getCreatedBy(), status);
}
```

### 3. Issue Responses
When a leader responds to an issue:
```java
// In ResponseService.createResponse()
if (issue.getCreatedBy() != null) {
    emailService.sendIssueResponseEmail(issue, savedResponse, issue.getCreatedBy());
}
```

## Testing

### 1. Verify Configuration
Check that your environment variables are set:
```bash
echo $GMAIL_EMAIL
echo $GMAIL_APP_PASSWORD
```

### 2. Test Async Email Endpoints
The system now includes async email testing:

```bash
# Test async email (returns immediately)
curl -X POST "http://localhost:8080/api/test/email/send-async" \
  -G \
  -d "to=your-email@gmail.com" \
  -d "subject=Async Test" \
  -d "body=Testing async email functionality"

# Test regular email (synchronous)
curl -X POST "http://localhost:8080/api/test/email/send-simple" \
  -G \
  -d "to=your-email@gmail.com" \
  -d "subject=Sync Test" \
  -d "body=Testing synchronous email functionality"
```

### 2. Test Email Service
You can test the email service by creating a simple test endpoint or by creating an issue through the API.

### 3. Check Logs
Monitor the application logs for email-related messages:
```
Email sent successfully to: [user@example.com]
```

## Troubleshooting

### Common Issues

1. **Authentication Failed**
   - **Outlook Users**: Microsoft has disabled basic authentication. You need OAuth 2.0 or switch to Gmail
   - **Gmail Users**: Verify your credentials and ensure you're using an App Password
   - Ensure you're using an App Password, not your regular password
   - Check if 2FA is enabled on your account

2. **Outlook Basic Authentication Disabled**
   - **Error**: "535 5.7.139 Authentication unsuccessful, basic authentication is disabled"
   - **Solution**: Switch to Gmail or implement OAuth 2.0 for Outlook
   - **Quick Fix**: Use Gmail with App Password (recommended)

2. **Connection Refused**
   - Verify the SMTP host and port
   - Check if your network allows SMTP connections
   - Ensure Outlook SMTP is not blocked

3. **Email Not Sent**
   - Check if the user has a valid email address
   - Verify the user's language preference is set
   - Check application logs for error messages

### Debug Mode

To enable email debugging, add this to your application properties:
```yaml
spring:
  mail:
    properties:
      mail:
        debug: true
```

## Security Considerations

1. **Never commit email credentials** to version control
2. **Use environment variables** for sensitive information
3. **Consider using a dedicated email service account** for production
4. **Implement rate limiting** if needed to prevent email abuse

## Thread Pool Configuration

The async email system uses a dedicated thread pool for email processing:

```java
@Bean(name = "emailTaskExecutor")
public Executor emailTaskExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(2);        // Minimum 2 threads always running
    executor.setMaxPoolSize(5);         // Maximum 5 threads during high load
    executor.setQueueCapacity(100);     // Queue up to 100 email requests
    executor.setThreadNamePrefix("EmailAsync-");
    executor.initialize();
    return executor;
}
```

**Thread Pool Benefits:**
- **Isolation**: Email processing doesn't affect main application threads
- **Scalability**: Can handle multiple emails simultaneously
- **Queue Management**: Prevents overwhelming the email service
- **Monitoring**: Easy to identify email-related threads in logs

## Future Enhancements

Potential improvements for the email system:
1. **Email templates** stored in database or external files
2. **Email queuing** for better performance
3. **Email tracking** and delivery confirmation
4. **Customizable notification preferences** per user
5. **Bulk email sending** for announcements
6. **Email attachments** support
7. **HTML email templates** for better formatting

## Support

If you encounter issues with the email system:
1. Check the application logs
2. Verify your Outlook account settings
3. Test with a simple email client first
4. Contact the development team with specific error messages
