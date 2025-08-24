# USSD Service Test Scripts

This directory contains comprehensive test scripts for the USSD service to verify all functionality including user registration, issue creation, and issue tracking.

## 📁 Available Scripts

### 1. `verify_ussd_setup.sh` - Setup Verification
**Purpose**: Verifies that the USSD service is properly configured and running
**Usage**: `./verify_ussd_setup.sh`
**What it checks**:
- Service health and availability
- Database connectivity
- Language service functionality
- User service functionality
- Issue service functionality

### 2. `test_ussd_quick.sh` - Quick Test (Non-Interactive)
**Purpose**: Runs a quick test of all major functionality without user interaction
**Usage**: `./test_ussd_quick.sh`
**What it tests**:
- Health check
- User registration flow
- Issue creation flow
- Issue tracking flow
- Multi-language support

### 3. `test_ussd.sh` - Comprehensive Test (Interactive)
**Purpose**: Full interactive testing with step-by-step verification
**Usage**: `./test_ussd.sh`
**What it tests**:
- Complete user journey
- All issue categories and descriptions
- Error handling scenarios
- Session management
- Multi-language flows
- Help and navigation

## 🚀 Getting Started

### Prerequisites
1. **Spring Boot Application Running**: Ensure your CES application is running on port 8080
2. **Database Access**: Database should be accessible and properly configured
3. **Dependencies**: All required services (UserService, IssueService, etc.) should be available

### Step 1: Verify Setup
```bash
chmod +x verify_ussd_setup.sh
./verify_ussd_setup.sh
```

This will check if everything is properly configured before running tests.

### Step 2: Run Quick Test
```bash
chmod +x test_ussd_quick.sh
./test_ussd_quick.sh
```

This gives you a quick overview of functionality without waiting for user input.

### Step 3: Run Comprehensive Test
```bash
chmod +x test_ussd.sh
./test_ussd.sh
```

This provides detailed, step-by-step testing with full verification.

## 📋 Test Coverage

### User Registration Flow
- ✅ Language selection (English, Kinyarwanda, French)
- ✅ First name input
- ✅ Last name input
- ✅ Middle name (optional)
- ✅ Account creation with generated credentials

### Issue Management
- ✅ Issue creation with 6 predefined categories
- ✅ Issue descriptions selection
- ✅ Automatic ticket ID generation
- ✅ Issue tracking with ticket IDs
- ✅ Multi-language issue interactions

### System Features
- ✅ Session management and persistence
- ✅ Multi-language support
- ✅ Error handling and validation
- ✅ Help and navigation
- ✅ Language switching

## 🔧 Manual Testing

### Basic cURL Commands

#### Health Check
```bash
curl "http://localhost:8080/api/ussd/health"
```

#### Start New Session
```bash
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=test123" \
  -d "phoneNumber=+250123456789" \
  -d "text="
```

#### Complete User Registration
```bash
# Select English
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=test123" \
  -d "phoneNumber=+250123456789" \
  -d "text=1"

# Enter names
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=test123" \
  -d "phoneNumber=+250123456789" \
  -d "text=1*John*Doe*#"
```

#### Create Issue
```bash
# Show main menu
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=test123" \
  -d "phoneNumber=+250123456789" \
  -d "text=1*John*Doe*#"

# Select report issue
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=test123" \
  -d "phoneNumber=+250123456789" \
  -d "text=1*John*Doe*#*1"

# Select category and description
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=test123" \
  -d "phoneNumber=+250123456789" \
  -d "text=1*John*Doe*#*1*1*2"
```

#### Track Issue
```bash
# Start tracking session
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=track123" \
  -d "phoneNumber=+250123456789" \
  -d "text="

# Select track issue
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=track123" \
  -d "phoneNumber=+250123456789" \
  -d "text=2"

# Enter ticket ID
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=track123" \
  -d "phoneNumber=+250123456789" \
  -d "text=2*TK12345"
```

## 🌍 Multi-language Testing

### English (Option 1)
```bash
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=en123" \
  -d "phoneNumber=+250111111111" \
  -d "text=1"
```

### Kinyarwanda (Option 2)
```bash
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=rw123" \
  -d "phoneNumber=+250222222222" \
  -d "text=2"
```

### French (Option 3)
```bash
curl -X POST "http://localhost:8080/api/ussd/test" \
  -d "sessionId=fr123" \
  -d "phoneNumber=+250333333333" \
  -d "text=3"
```

## 🐛 Troubleshooting

### Common Issues

#### Service Not Responding
```bash
# Check if application is running
curl "http://localhost:8080/api/ussd/health"

# Check application logs for errors
# Ensure port 8080 is not blocked
```

#### Database Connection Issues
```bash
# Verify database is running
# Check application.yml configuration
# Ensure database credentials are correct
```

#### Session Issues
```bash
# Check if sessions are being created
# Verify session storage implementation
# Check for memory issues
```

### Debug Mode
For detailed debugging, check the application logs for:
- USSD request/response logging
- Session state transitions
- Error details and stack traces
- Database query logs

## 📊 Expected Test Results

### Successful Test Run Should Show:
1. ✅ Health check returns "USSD Service is running"
2. ✅ User registration creates account successfully
3. ✅ Issue creation generates ticket ID
4. ✅ Issue tracking shows status information
5. ✅ Multi-language support works in all languages
6. ✅ Error handling provides user-friendly messages
7. ✅ Session management maintains state correctly

### Test Output Format:
```
🔄 STEP: [Step Name]
📤 SENDING:
   Session ID: [session_id]
   Phone: [phone_number]
   Text: '[user_input]'

📥 RESPONSE:
[USSD_response_message]

----------------------------------------
```

## 🎯 Next Steps After Testing

1. **Verify All Functionality**: Ensure all test scenarios pass
2. **Check Database**: Verify users and issues are created correctly
3. **Monitor Logs**: Check for any errors or warnings
4. **Performance Testing**: Test with multiple concurrent users
5. **Integration Testing**: Test with actual USSD gateway
6. **Production Deployment**: Deploy to production environment

## 📞 Support

If you encounter issues during testing:
1. Check the application logs for detailed error information
2. Verify all dependencies are properly configured
3. Ensure database connectivity and permissions
4. Check network and firewall configurations
5. Review the USSD service implementation for any bugs

---

**Happy Testing! 🎉**
