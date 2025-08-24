#!/bin/bash

# Simple Email Test Script
echo "Testing Email Service..."
echo "========================"

# Test the simple email endpoint
echo "Testing simple email endpoint..."
curl -X POST "http://localhost:8080/api/test/email/send-simple" \
  -G \
  -d "to=${GMAIL_EMAIL:-your-email@gmail.com}" \
  -d "subject=Test Email from CES System" \
  -d "body=This is a test email to verify the email service is working correctly after switching to Gmail."

echo -e "\n\nEmail test completed. Check your inbox for the test message."
