#!/bin/bash

BASE_URL="http://localhost:8080"
SESSION_ID="lang_test_$(date +%s)"
PHONE_NUMBER="+250$(date +%s)"

echo "=========================================="
echo "LANGUAGE MAPPING TEST"
echo "=========================================="
echo "Base URL: $BASE_URL"
echo "Session ID: $SESSION_ID"
echo "Phone Number: $PHONE_NUMBER"
echo "=========================================="
echo ""

# Function to make USSD request and display results
make_ussd_request() {
    local step_name="$1"
    local session_id="$2"
    local phone_number="$3"
    local text="$4"
    
    echo "🔄 $step_name"
    echo "📤 Sending: sessionId=$session_id, phone=$phone_number, text='$text'"
    
    local response=$(curl -s -X POST "$BASE_URL/api/ussd/test" \
        -d "sessionId=$session_id" \
        -d "phoneNumber=$phone_number" \
        -d "text=$text")
    
    echo "📥 Response: $response"
    echo "----------------------------------------"
    echo ""
}

echo "🏥 Health Check:"
make_ussd_request "Health Check" "" "" ""

echo "🌍 Testing Language Selection and User Creation:"
echo ""

# Test English language selection
echo "1. Testing English Language (Option 1):"
make_ussd_request "Start Session" "$SESSION_ID" "$PHONE_NUMBER" ""
make_ussd_request "Select English" "$SESSION_ID" "$PHONE_NUMBER" "1"
make_ussd_request "Enter Names" "$SESSION_ID" "$PHONE_NUMBER" "1*John*Doe*#"

echo "✅ English language test completed!"
echo ""

# Test Kinyarwanda language selection
echo "2. Testing Kinyarwanda Language (Option 2):"
RW_SESSION_ID="rw_$(date +%s)"
make_ussd_request "Start Kinyarwanda Session" "$RW_SESSION_ID" "$PHONE_NUMBER" ""
make_ussd_request "Select Kinyarwanda" "$RW_SESSION_ID" "$PHONE_NUMBER" "2"
make_ussd_request "Enter Names in Kinyarwanda" "$RW_SESSION_ID" "$PHONE_NUMBER" "2*Uwimana*Niyonsaba*#"

echo "✅ Kinyarwanda language test completed!"
echo ""

# Test French language selection
echo "3. Testing French Language (Option 3):"
FR_SESSION_ID="fr_$(date +%s)"
make_ussd_request "Start French Session" "$FR_SESSION_ID" "$PHONE_NUMBER" ""
make_ussd_request "Select French" "$FR_SESSION_ID" "$PHONE_NUMBER" "3"
make_ussd_request "Enter Names in French" "$FR_SESSION_ID" "$PHONE_NUMBER" "3*Marie*Dubois*#"

echo "✅ French language test completed!"
echo ""

echo "=========================================="
echo "LANGUAGE MAPPING TEST COMPLETED!"
echo "=========================================="
echo ""
echo "📋 What was tested:"
echo "   ✓ English language selection and user creation"
echo "   ✓ Kinyarwanda language selection and user creation"
echo "   ✓ French language selection and user creation"
echo ""
echo "🔍 Check the responses above for:"
echo "   - No language mapping errors"
echo "   - Proper user creation messages"
echo "   - Correct language-specific responses"
echo ""
echo "🎯 If all tests pass, the language mapping is working correctly!"
echo "=========================================="
