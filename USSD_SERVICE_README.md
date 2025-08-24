# USSD Service for Citizen Engagement System

## Overview
This USSD service allows citizens to register, report issues, and track their submitted issues through simple text-based USSD menus, making it accessible to users with basic mobile phones.

## Features

### User Registration Flow
1. **Language Selection**: Users choose their preferred language (English, Kinyarwanda, French)
2. **Name Collection**: 
   - First name (required)
   - Last name (required) 
   - Middle name (optional)
3. **Account Creation**: Automatically generates dummy email and password
4. **Main Menu**: Access to system features including issue reporting

### Issue Management
1. **Issue Creation**: Report issues with predefined categories and descriptions
2. **Issue Tracking**: Track existing issues using ticket IDs
3. **Multi-language Support**: All issue interactions in user's preferred language

### Existing User Flow
- If phone number exists in database, shows welcome back message
- Displays main menu in user's preferred language
- Direct access to issue creation and tracking

### Multi-language Support
- **English (en)**: Primary language
- **Kinyarwanda (rw)**: Local language for Rwanda
- **French (fr)**: International language support

## API Endpoints

### USSD Callback (Production)
```
POST /api/ussd/callback
Content-Type: application/x-www-form-urlencoded

Parameters:
- sessionId: USSD session identifier
- serviceCode: USSD service code
- phoneNumber: User's phone number
- text: User input text
```

### Test Endpoint (Development)
```
POST /api/ussd/test
Content-Type: application/x-www-form-urlencoded

Parameters:
- sessionId: Test session identifier
- phoneNumber: Test phone number
- text: Test input text
```

### Health Check
```
GET /api/ussd/health
```

## USSD Menu Flow

### New User Registration
```
Welcome to Citizen Engagement System!
Please select your language:
1. English
2. Kinyarwanda
3. French

→ User selects language (e.g., "1")

Please enter your first name:
→ User enters first name

Please enter your last name:
→ User enters last name

Please enter your middle name (optional):
Press # to skip
→ User enters middle name or skips

Registration successful!
Welcome to CES!
1. Report Issue
2. Track Issue
3. View Announcements
4. Help
5. Change Language
```

### Issue Creation Flow
```
1. Report Issue
→ Shows issue categories

Report an Issue:
1. Health
2. Security
3. Infrastructure
4. Education
5. Environment
6. Other

→ User selects category (e.g., "1")

Please select description:
1. Poor service quality
2. Safety concerns
3. Maintenance needed
4. Access issues
5. Other

→ User selects description (e.g., "2")

Issue created successfully!
Ticket ID: TK12345
Category: Health
Please save this ticket ID to track your issue.
```

### Issue Tracking Flow
```
2. Track Issue
→ Prompts for ticket ID

Please enter your ticket ID:
→ User enters ticket ID (e.g., "TK12345")

Issue Status for Ticket: TK12345
Status: Under Review
Response: Your issue is being processed. We will contact you soon.
```

### Existing User
```
Welcome back [FirstName]!
Welcome to CES!
1. Report Issue
2. Track Issue
3. View Announcements
4. Help
5. Change Language
```

## Technical Implementation

### Services
- **USSDService**: Main service handling USSD logic and user sessions
- **LanguageService**: Multi-language message management
- **UserService**: User creation and management
- **IssueService**: Issue creation and management

### Session Management
- In-memory session storage for USSD interactions
- Session state tracking for complex flows
- Issue creation session management
- Automatic session cleanup

### Issue Categories
1. **Health**: Healthcare and medical services
2. **Security**: Safety and security concerns
3. **Infrastructure**: Roads, buildings, utilities
4. **Education**: Schools and educational services
5. **Environment**: Environmental issues
6. **Other**: Miscellaneous concerns

### Issue Descriptions
1. **Poor service quality**: Service delivery issues
2. **Safety concerns**: Security and safety issues
3. **Maintenance needed**: Repair and maintenance
4. **Access issues**: Accessibility problems
5. **Other**: Additional descriptions

## Usage Examples

### Testing with cURL

#### Complete Issue Creation Flow
```bash
# 1. Start session
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=issue001" \
  -d "phoneNumber=+250111222333" \
  -d "text="

# 2. Select English language
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=issue001" \
  -d "phoneNumber=+250111222333" \
  -d "text=1"

# 3. Enter names
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=issue001" \
  -d "phoneNumber=+250111222333" \
  -d "text=1*Alice*Johnson*#"

# 4. Select Report Issue (option 1)
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=issue001" \
  -d "phoneNumber=+250111222333" \
  -d "text=1*Alice*Johnson*#*1"

# 5. Select Health category (option 1)
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=issue001" \
  -d "phoneNumber=+250111222333" \
  -d "text=1*Alice*Johnson*#*1*1"

# 6. Select Safety concerns description (option 2)
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=issue001" \
  -d "phoneNumber=+250111222333" \
  -d "text=1*Alice*Johnson*#*1*1*2"
```

#### Issue Tracking Flow
```bash
# 1. Start new session for existing user
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=track001" \
  -d "phoneNumber=+250111222333" \
  -d "text="

# 2. Select Track Issue (option 2)
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=track001" \
  -d "phoneNumber=+250111222333" \
  -d "text=2"

# 3. Enter ticket ID
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=track001" \
  -d "phoneNumber=+250111222333" \
  -d "text=2*TK12345"
```

#### Different Language Testing
```bash
# Kinyarwanda issue creation
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=rw001" \
  -d "phoneNumber=+250123456789" \
  -d "text=2"  # Select Kinyarwanda

# French issue creation
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=fr001" \
  -d "phoneNumber=+250987654321" \
  -d "text=3"  # Select French
```

## Configuration

### Language Messages
Language messages are configured in `LanguageService.java` and can be easily extended or modified.

### Issue Categories and Descriptions
Predefined issue categories and descriptions are hardcoded but can be made configurable through database or configuration files.

### Session Storage
Currently uses in-memory storage. For production, consider:
- Redis for distributed sessions
- Database persistence
- Session TTL management

## Future Enhancements

1. **Real Issue Tracking**: Implement actual issue status checking
2. **Response Display**: Show actual responses from officials
3. **Issue Updates**: Allow users to update existing issues
4. **Photo Attachments**: Support for image uploads via MMS
5. **SMS Notifications**: Send updates via SMS
6. **Payment Integration**: Add payment processing for premium features
7. **Analytics**: Track USSD usage patterns and user behavior

## Security Considerations

1. **Input Validation**: All user inputs are validated and sanitized
2. **Rate Limiting**: Consider implementing rate limiting for USSD endpoints
3. **Session Security**: Implement session timeout and validation
4. **Phone Verification**: Consider SMS verification for phone numbers
5. **Password Security**: Generated passwords should be changed on first web login
6. **Issue Privacy**: Ensure sensitive issue information is protected

## Troubleshooting

### Common Issues
1. **Session Not Found**: Check if sessionId is being passed correctly
2. **Language Not Set**: Ensure language selection step is completed
3. **User Creation Failed**: Check database connectivity and user constraints
4. **Issue Creation Failed**: Verify IssueService is properly configured
5. **Ticket ID Not Found**: Ensure ticket ID format is correct

### Logging
The service provides comprehensive logging for debugging:
- USSD request/response logging
- User creation success/failure logging
- Issue creation and tracking logging
- Session state transitions
- Error details with stack traces

### Testing Checklist
- [ ] User registration flow works in all languages
- [ ] Issue creation flow works with all categories
- [ ] Issue tracking returns appropriate responses
- [ ] Session management handles multiple users
- [ ] Error handling provides user-friendly messages
- [ ] Multi-language support works correctly
