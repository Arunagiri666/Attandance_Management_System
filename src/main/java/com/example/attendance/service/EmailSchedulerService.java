package com.example.attendance.service;

import com.example.attendance.entity.Student;
import com.example.attendance.repository.AttendanceRepository;
import com.example.attendance.repository.StudentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmailSchedulerService {

    private static final Logger logger = LoggerFactory.getLogger(EmailSchedulerService.class);

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private EmailService emailService;

    @Value("${attendance.alert.threshold:75.0}")
    private double attendanceThreshold;

    @Value("${attendance.alert.enabled:true}")
    private boolean alertsEnabled;

    /**
     * Scheduled task to send low attendance alerts daily at 6:00 PM
     * Cron format: second, minute, hour, day of month, month, day of week
     */
    @Scheduled(cron = "${attendance.alert.schedule:0 0 18 * * *}")
    public void sendDailyLowAttendanceAlerts() {
        if (!alertsEnabled) {
            logger.info("Automatic attendance alerts are disabled");
            return;
        }

        logger.info("Starting daily low attendance alert check...");

        List<Student> allStudents = studentRepository.findAll();
        int alertsSent = 0;

        for (Student student : allStudents) {
            try {
                long totalDays = attendanceRepository.countTotalDays(student);
                long presentDays = attendanceRepository.countPresentDays(student);

                if (totalDays > 0) {
                    double percentage = (double) presentDays / totalDays * 100;

                    if (percentage < attendanceThreshold) {
                        emailService.sendLowAttendanceAlert(
                                student.getEmail(),
                                student.getName(),
                                percentage);
                        alertsSent++;
                        logger.info("Alert sent to {} - Attendance: {:.2f}%",
                                student.getName(), percentage);
                    }
                }
            } catch (Exception e) {
                logger.error("Error processing student {}: {}",
                        student.getName(), e.getMessage());
            }
        }

        logger.info("Daily attendance alert check completed. Alerts sent: {}", alertsSent);
    }

    /**
     * Manual trigger for low attendance alerts
     */
    public int sendLowAttendanceAlertsNow() {
        logger.info("Manually triggered low attendance alert check");

        List<Student> allStudents = studentRepository.findAll();
        int alertsSent = 0;

        for (Student student : allStudents) {
            try {
                long totalDays = attendanceRepository.countTotalDays(student);
                long presentDays = attendanceRepository.countPresentDays(student);

                if (totalDays > 0) {
                    double percentage = (double) presentDays / totalDays * 100;

                    if (percentage < attendanceThreshold) {
                        emailService.sendLowAttendanceAlert(
                                student.getEmail(),
                                student.getName(),
                                percentage);
                        alertsSent++;
                    }
                }
            } catch (Exception e) {
                logger.error("Error processing student {}: {}",
                        student.getName(), e.getMessage());
            }
        }

        logger.info("Manual alert check completed. Alerts sent: {}", alertsSent);
        return alertsSent;
    }
}
