# Email Configuration Guide

## Gmail Setup Instructions

To enable email sending in the attendance system, you need to configure your Gmail account with an App Password.

### Step 1: Enable 2-Factor Authentication

1. Go to your Google Account: https://myaccount.google.com/
2. Navigate to **Security** → **2-Step Verification**
3. Follow the prompts to enable 2-Step Verification

### Step 2: Generate App Password

1. Go to https://myaccount.google.com/apppasswords
2. Select app: **Mail**
3. Select device: **Other (Custom name)**
4. Enter name: **Attendance System**
5. Click **Generate**
6. Copy the 16-character password (without spaces)

### Step 3: Update application.properties

Open `src/main/resources/application.properties` and update:

```properties
spring.mail.username=your-actual-email@gmail.com
spring.mail.password=xxxx xxxx xxxx xxxx  # Your 16-character app password
```

**Important**: Do NOT use your regular Gmail password. Use the App Password generated in Step 2.

## Email Configuration Options

### Attendance Alert Settings

Configure automatic low attendance alerts:

```properties
# Attendance threshold percentage (default: 75%)
attendance.alert.threshold=75.0

# Enable/disable automatic email alerts (default: true)
attendance.alert.enabled=true

# Schedule for automatic alerts (default: daily at 6:00 PM)
# Cron format: second minute hour day month weekday
attendance.alert.schedule=0 0 18 * * *
```

### Cron Schedule Examples

- Daily at 6:00 PM: `0 0 18 * * *`
- Daily at 9:00 AM: `0 0 9 * * *`
- Every Monday at 10:00 AM: `0 0 10 * * MON`
- Every weekday at 5:00 PM: `0 0 17 * * MON-FRI`

## Features

### Automatic Email Features

1. **Scheduled Daily Alerts**: Automatically sends low attendance alerts daily at configured time
2. **Immediate Alerts**: Sends alert immediately when attendance drops below threshold after marking
3. **Configurable Threshold**: Set custom attendance percentage threshold

### Manual Email Features

1. **Single Student Email**: Send custom emails to individual students
2. **Class Bulk Email**: Send same message to all students in a class
3. **Manual Alert Trigger**: Manually trigger low attendance alerts anytime

## Usage

### For Teachers

1. **Send Custom Email**:
   - Click "Send Email" button on dashboard
   - Select "Single Student" or "Entire Class"
   - Compose your message
   - Click "Send Email"

2. **Trigger Low Attendance Alerts**:
   - Click "Send Email" button
   - Select "Low Attendance Alerts"
   - Click "Send Alerts"

### Automatic Behavior

- When marking attendance, if student's attendance falls below threshold, an alert is automatically sent
- Daily scheduled task checks all students and sends alerts to those below threshold

## Troubleshooting

### Emails Not Sending

1. **Check Gmail credentials**: Ensure you're using App Password, not regular password
2. **Check 2FA**: Ensure 2-Factor Authentication is enabled
3. **Check logs**: Look for error messages in console output
4. **Test connection**: Try sending a manual email first

### Common Errors

- **Authentication failed**: Wrong email or app password
- **Connection timeout**: Check internet connection or firewall settings
- **Invalid recipient**: Verify student email addresses in database

## Security Notes

- Never commit `application.properties` with real credentials to version control
- Use environment variables for production deployments
- Regularly rotate App Passwords
- Keep attendance.alert.enabled=false during development/testing to avoid sending real emails
