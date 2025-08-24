#!/bin/bash

BASE_URL="http://localhost:8080"
SESSION_ID="quick_$(date +%s)"
PHONE_NUMBER="+250$(date +%s)"

echo "=========================================="
echo "QUICK USSD SERVICE TESTING (NON-INTERACTIVE)"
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

# Quick test flow
echo "🏥 Health Check:"
make_ussd_request "Health Check" "" "" ""

echo "🚀 New User Registration Flow:"
make_ussd_request "Start Session" "$SESSION_ID" "$PHONE_NUMBER" ""
make_ussd_request "Select English" "$SESSION_ID" "$PHONE_NUMBER" "1"
make_ussd_request "Enter Names" "$SESSION_ID" "$PHONE_NUMBER" "1*John*Doe*#"

echo "📝 Issue Creation Flow:"
make_ussd_request "Show Main Menu" "$SESSION_ID" "$PHONE_NUMBER" "1*John*Doe*#"
make_ussd_request "Select Report Issue" "$SESSION_ID" "$PHONE_NUMBER" "1*John*Doe*#*1"
make_ussd_request "Select Health Category" "$SESSION_ID" "$PHONE_NUMBER" "1*John*Doe*#*1*1"
make_ussd_request "Select Safety Description" "$SESSION_ID" "$PHONE_NUMBER" "1*John*Doe*#*1*1*2"

echo "🔍 Issue Tracking Flow:"
TRACK_SESSION_ID="track_$(date +%s)"
make_ussd_request "Start Tracking Session" "$TRACK_SESSION_ID" "$PHONE_NUMBER" ""
make_ussd_request "Select Track Issue" "$TRACK_SESSION_ID" "$PHONE_NUMBER" "2"
make_ussd_request "Enter Ticket ID" "$TRACK_SESSION_ID" "$PHONE_NUMBER" "2*TK12345"

echo "🌍 Multi-language Test:"
RW_SESSION_ID="rw_$(date +%s)"
make_ussd_request "Kinyarwanda Session" "$RW_SESSION_ID" "$PHONE_NUMBER" ""
make_ussd_request "Select Kinyarwanda" "$RW_SESSION_ID" "$PHONE_NUMBER" "2"
make_ussd_request "Enter Names in Kinyarwanda" "$RW_SESSION_ID" "$PHONE_NUMBER" "2*Uwimana*Niyonsaba*#"

echo "✅ Quick Test Completed!"
echo "Check the responses above to verify functionality."
