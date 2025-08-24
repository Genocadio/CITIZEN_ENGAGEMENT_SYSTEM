#!/bin/bash

BASE_URL="http://localhost:8080"

echo "=========================================="
echo "USSD SERVICE SETUP VERIFICATION"
echo "=========================================="
echo "Base URL: $BASE_URL"
echo ""

# Check if service is running
echo "🔍 Checking if USSD service is running..."
HEALTH_RESPONSE=$(curl -s "$BASE_URL/api/ussd/health")

if [[ "$HEALTH_RESPONSE" == *"USSD Service is running"* ]]; then
    echo "✅ USSD Service is running and healthy"
else
    echo "❌ USSD Service is not responding properly"
    echo "Response: $HEALTH_RESPONSE"
    echo ""
    echo "Please ensure:"
    echo "1. Spring Boot application is running"
    echo "2. Port 8080 is accessible"
    echo "3. USSD endpoints are properly configured"
    exit 1
fi

echo ""

# Check required dependencies
echo "🔍 Checking required services..."
echo ""

# Check if database is accessible (basic check)
echo "📊 Database connectivity check..."
DB_CHECK=$(curl -s -X POST "$BASE_URL/api/ussd/test" \
    -d "sessionId=verify_$(date +%s)" \
    -d "phoneNumber=+250999999999" \
    -d "text=")

if [[ "$DB_CHECK" == *"Welcome to Citizen Engagement System"* ]]; then
    echo "✅ Database connectivity: OK"
elif [[ "$DB_CHECK" == *"error"* ]] || [[ "$DB_CHECK" == *"Error"* ]]; then
    echo "❌ Database connectivity: FAILED"
    echo "Response: $DB_CHECK"
else
    echo "⚠️  Database connectivity: UNKNOWN"
    echo "Response: $DB_CHECK"
fi

echo ""

# Check language service
echo "🌍 Language service check..."
LANG_CHECK=$(curl -s -X POST "$BASE_URL/api/ussd/test" \
    -d "sessionId=verify_$(date +%s)" \
    -d "phoneNumber=+250999999998" \
    -d "text=1")

if [[ "$LANG_CHECK" == *"Please enter your first name"* ]]; then
    echo "✅ Language service: OK"
elif [[ "$LANG_CHECK" == *"error"* ]] || [[ "$LANG_CHECK" == *"Error"* ]]; then
    echo "❌ Language service: FAILED"
    echo "Response: $LANG_CHECK"
else
    echo "⚠️  Language service: UNKNOWN"
    echo "Response: $LANG_CHECK"
fi

echo ""

# Check user service
echo "👤 User service check..."
USER_CHECK=$(curl -s -X POST "$BASE_URL/api/ussd/test" \
    -d "sessionId=verify_$(date +%s)" \
    -d "phoneNumber=+250999999997" \
    -d "text=1*Test*User*#")

if [[ "$USER_CHECK" == *"Registration successful"* ]] || [[ "$USER_CHECK" == *"Welcome to CES"* ]]; then
    echo "✅ User service: OK"
elif [[ "$USER_CHECK" == *"error"* ]] || [[ "$USER_CHECK" == *"Error"* ]]; then
    echo "❌ User service: FAILED"
    echo "Response: $USER_CHECK"
else
    echo "⚠️  User service: UNKNOWN"
    echo "Response: $USER_CHECK"
fi

echo ""

# Check issue service
echo "📝 Issue service check..."
ISSUE_CHECK=$(curl -s -X POST "$BASE_URL/api/ussd/test" \
    -d "sessionId=verify_$(date +%s)" \
    -d "phoneNumber=+250999999996" \
    -d "text=1*Test*User*#*1")

if [[ "$ISSUE_CHECK" == *"Report an Issue"* ]] || [[ "$ISSUE_CHECK" == *"select issue category"* ]]; then
    echo "✅ Issue service: OK"
elif [[ "$ISSUE_CHECK" == *"error"* ]] || [[ "$ISSUE_CHECK" == *"Error"* ]]; then
    echo "❌ Issue service: FAILED"
    echo "Response: $ISSUE_CHECK"
else
    echo "⚠️  Issue service: UNKNOWN"
    echo "Response: $ISSUE_CHECK"
fi

echo ""

# Summary
echo "=========================================="
echo "VERIFICATION SUMMARY"
echo "=========================================="
echo ""

if [[ "$HEALTH_RESPONSE" == *"USSD Service is running"* ]]; then
    echo "🎉 USSD Service is ready for testing!"
    echo ""
    echo "📋 Next steps:"
    echo "1. Run comprehensive test: ./test_ussd.sh"
    echo "2. Run quick test: ./test_ussd_quick.sh"
    echo "3. Test specific flows manually with curl"
    echo ""
    echo "🔧 Test endpoints:"
    echo "   - Health: GET $BASE_URL/api/ussd/health"
    echo "   - Test: POST $BASE_URL/api/ussd/test"
    echo "   - Production: POST $BASE_URL/api/ussd/callback"
else
    echo "❌ USSD Service setup verification failed"
    echo "Please check the errors above and fix them before testing"
    exit 1
fi

echo "=========================================="
