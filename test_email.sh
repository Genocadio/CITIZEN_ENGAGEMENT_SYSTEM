#!/bin/bash

# Test Email Functionality Script
# This script tests the email service endpoints

echo "Testing Email Service..."
echo "========================"

# Set your test email here
TEST_EMAIL="your-test-email@example.com"

# Test 1: Simple email endpoint
echo "Test 1: Testing simple email endpoint..."
curl -X POST "http://localhost:8080/api/test/email/send-simple" \
  -G \
  -d "to=$TEST_EMAIL" \
  -d "subject=Test Email from CES" \
  -d "body=This is a test email to verify the email service is working correctly." \
  -H "Content-Type: application/json"

echo -e "\n\n"

# Test 2: Full email endpoint
echo "Test 2: Testing full email endpoint..."
curl -X POST "http://localhost:8080/api/test/email/send" \
  -H "Content-Type: application/json" \
  -d "{
    \"to\": [\"$TEST_EMAIL\"],
    \"subject\": \"Full Test Email from CES\",
    \"body\": \"This is a comprehensive test email with full request body.\",
    \"isHtml\": false
  }"

echo -e "\n\n"
echo "Email tests completed. Check your email inbox for test messages."
echo "Note: Make sure your email configuration is properly set up in environment variables."
