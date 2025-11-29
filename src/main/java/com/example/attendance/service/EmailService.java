package com.example.attendance.service;

import com.example.attendance.entity.Student;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired
    private JavaMailSender mailSender;

    /**
     * Send low attendance alert to a student
     */
    public void sendLowAttendanceAlert(String toEmail, String studentName, double percentage) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Low Attendance Alert: " + studentName);
        message.setText("Dear Student/Parent,\n\n" +
                "This is to inform you that the attendance for " + studentName +
                " has dropped to " + String.format("%.2f", percentage) + "%.\n" +
                "Please take necessary actions.\n\n" +
                "Regards,\nAttendance System Admin");

        sendEmail(message, toEmail);
    }

    /**
     * Send custom email to a single student
     */
    public void sendCustomEmail(String toEmail, String studentName, String subject, String messageBody) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject(subject);
        message.setText("Dear " + studentName + ",\n\n" +
                messageBody + "\n\n" +
                "Regards,\nAttendance System");

        sendEmail(message, toEmail);
    }

    /**
     * Send bulk email to multiple students
     */
    public void sendBulkEmail(List<Student> students, String subject, String messageBody) {
        int successCount = 0;
        int failureCount = 0;

        for (Student student : students) {
            try {
                sendCustomEmail(student.getEmail(), student.getName(), subject, messageBody);
                successCount++;
            } catch (Exception e) {
                logger.error("Failed to send email to {}: {}", student.getEmail(), e.getMessage());
                failureCount++;
            }
        }

        logger.info("Bulk email completed. Success: {}, Failed: {}", successCount, failureCount);
    }

    /**
     * Send attendance report to a student
     */
    public void sendAttendanceReport(String toEmail, String studentName, long presentDays, long totalDays,
            double percentage) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(toEmail);
        message.setSubject("Attendance Report: " + studentName);
        message.setText("Dear " + studentName + ",\n\n" +
                "Here is your attendance summary:\n" +
                "Present Days: " + presentDays + "\n" +
                "Total Days: " + totalDays + "\n" +
                "Attendance Percentage: " + String.format("%.2f", percentage) + "%\n\n" +
                (percentage < 75.0 ? "⚠️ Warning: Your attendance is below the required 75%.\n\n" : "") +
                "Regards,\nAttendance System");

        sendEmail(message, toEmail);
    }

    /**
     * Helper method to send email with error handling
     */
    private void sendEmail(SimpleMailMessage message, String toEmail) {
        try {
            mailSender.send(message);
            logger.info("Email sent successfully to {}", toEmail);
        } catch (Exception e) {
            logger.error("Failed to send email to {}: {}", toEmail, e.getMessage());
            throw new RuntimeException("Failed to send email: " + e.getMessage());
        }
    }
}
