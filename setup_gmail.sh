#!/bin/bash

echo "Gmail Email Setup for CES System"
echo "================================"
echo ""

echo "This script will help you set up Gmail for the CES email system."
echo ""

# Check if Gmail credentials are already set
if [ ! -z "$GMAIL_EMAIL" ] && [ ! -z "$GMAIL_APP_PASSWORD" ]; then
    echo "✅ Gmail credentials are already set:"
    echo "   Email: $GMAIL_EMAIL"
    echo "   App Password: [HIDDEN]"
    echo ""
    echo "You can now test the email system."
    exit 0
fi

echo "📧 Gmail Setup Instructions:"
echo ""
echo "1. Go to your Google Account settings:"
echo "   https://myaccount.google.com/"
echo ""
echo "2. Navigate to Security > 2-Step Verification"
echo ""
echo "3. Generate an App Password:"
echo "   - Select 'Mail' as the app type"
echo "   - Copy the generated 16-character password"
echo ""
echo "4. Set the environment variables:"
echo ""

# Prompt for email
read -p "Enter your Gmail address: " gmail_email

if [ -z "$gmail_email" ]; then
    echo "❌ Email address is required. Exiting."
    exit 1
fi

# Prompt for app password
read -s -p "Enter your Gmail App Password: " gmail_app_password
echo ""

if [ -z "$gmail_app_password" ]; then
    echo "❌ App Password is required. Exiting."
    exit 1
fi

echo ""
echo "🔧 Setting environment variables..."

# Add to shell profile
shell_profile=""
if [ -f "$HOME/.zshrc" ]; then
    shell_profile="$HOME/.zshrc"
elif [ -f "$HOME/.bashrc" ]; then
    shell_profile="$HOME/.bashrc"
elif [ -f "$HOME/.bash_profile" ]; then
    shell_profile="$HOME/.bash_profile"
else
    echo "❌ Could not find shell profile file. Please set these manually:"
    echo ""
    echo "export GMAIL_EMAIL=\"$gmail_email\""
    echo "export GMAIL_APP_PASSWORD=\"$gmail_app_password\""
    echo ""
    echo "Then restart your terminal or run: source ~/.zshrc (or .bashrc)"
    exit 1
fi

# Add environment variables to shell profile
echo "" >> "$shell_profile"
echo "# CES Email Configuration" >> "$shell_profile"
echo "export GMAIL_EMAIL=\"$gmail_email\"" >> "$shell_profile"
echo "export GMAIL_APP_PASSWORD=\"$gmail_app_password\"" >> "$shell_profile"

echo "✅ Environment variables added to $shell_profile"
echo ""
echo "🔄 To apply changes, either:"
echo "   1. Restart your terminal, OR"
echo "   2. Run: source $shell_profile"
echo ""
echo "🧪 After applying changes, test the email system with:"
echo "   ./test_email_simple.sh"
echo ""
echo "📚 For more information, see: EMAIL_SETUP_README.md"
