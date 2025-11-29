package com.example.attendance.controller;

import com.example.attendance.entity.ClassEntity;
import com.example.attendance.entity.Student;
import com.example.attendance.repository.ClassRepository;
import com.example.attendance.repository.StudentRepository;
import com.example.attendance.service.EmailSchedulerService;
import com.example.attendance.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/email")
public class EmailController {

    @Autowired
    private EmailService emailService;

    @Autowired
    private EmailSchedulerService emailSchedulerService;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ClassRepository classRepository;

    /**
     * Show email compose page for teachers
     */
    @GetMapping("/compose")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    public String showEmailComposePage(Model model) {
        model.addAttribute("classes", classRepository.findAll());
        model.addAttribute("students", studentRepository.findAll());
        return "teacher/send_email";
    }

    /**
     * Send custom email to a single student
     */
    @PostMapping("/send-to-student")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> sendToStudent(
            @RequestParam Long studentId,
            @RequestParam String subject,
            @RequestParam String message) {

        Map<String, Object> response = new HashMap<>();

        try {
            Student student = studentRepository.findById(studentId)
                    .orElseThrow(() -> new IllegalArgumentException("Student not found"));

            emailService.sendCustomEmail(student.getEmail(), student.getName(), subject, message);

            response.put("success", true);
            response.put("message", "Email sent successfully to " + student.getName());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to send email: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Send bulk email to all students in a class
     */
    @PostMapping("/send-to-class")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> sendToClass(
            @RequestParam Long classId,
            @RequestParam String subject,
            @RequestParam String message) {

        Map<String, Object> response = new HashMap<>();

        try {
            ClassEntity classEntity = classRepository.findById(classId)
                    .orElseThrow(() -> new IllegalArgumentException("Class not found"));

            List<Student> students = studentRepository.findByClassEntity(classEntity);

            if (students.isEmpty()) {
                response.put("success", false);
                response.put("message", "No students found in this class");
                return ResponseEntity.badRequest().body(response);
            }

            emailService.sendBulkEmail(students, subject, message);

            response.put("success", true);
            response.put("message", "Emails sent to " + students.size() + " students");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to send emails: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Manually trigger low attendance alerts
     */
    @PostMapping("/send-low-attendance-alerts")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> sendLowAttendanceAlerts() {
        Map<String, Object> response = new HashMap<>();

        try {
            int alertsSent = emailSchedulerService.sendLowAttendanceAlertsNow();

            response.put("success", true);
            response.put("message", "Low attendance alerts sent to " + alertsSent + " students");
            response.put("count", alertsSent);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Failed to send alerts: " + e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * Get students by class for AJAX requests
     */
    @GetMapping("/students-by-class/{classId}")
    @PreAuthorize("hasAnyRole('TEACHER', 'ADMIN')")
    @ResponseBody
    public ResponseEntity<List<Student>> getStudentsByClass(@PathVariable Long classId) {
        try {
            ClassEntity classEntity = classRepository.findById(classId)
                    .orElseThrow(() -> new IllegalArgumentException("Class not found"));

            List<Student> students = studentRepository.findByClassEntity(classEntity);
            return ResponseEntity.ok(students);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
