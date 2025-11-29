package com.example.attendance.controller;

import com.example.attendance.entity.Attendance;
import com.example.attendance.entity.ClassEntity;
import com.example.attendance.entity.User;
import com.example.attendance.repository.ClassRepository;
import com.example.attendance.repository.UserRepository;
import com.example.attendance.service.AttendanceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/teacher")
public class TeacherController {

    @Autowired
    private ClassRepository classRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AttendanceService attendanceService;

    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User teacher = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        List<ClassEntity> classes = classRepository.findByTeacher(teacher);
        model.addAttribute("classes", classes);
        return "teacher/dashboard";
    }

    @GetMapping("/class/{id}")
    public String viewClass(@PathVariable Long id, Model model) {
        ClassEntity classEntity = classRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Class not found"));
        model.addAttribute("class", classEntity);
        model.addAttribute("today", LocalDate.now());
        return "teacher/class_details";
    }

    @PostMapping("/attendance/mark")
    public String markAttendance(@RequestParam Long classId, @RequestParam Long studentId,
            @RequestParam String status) {
        attendanceService.markAttendance(classId, studentId, LocalDate.now(), Attendance.Status.valueOf(status));
        return "redirect:/teacher/class/" + classId;
    }
}
