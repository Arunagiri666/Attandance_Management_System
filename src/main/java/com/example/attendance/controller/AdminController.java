package com.example.attendance.controller;

import com.example.attendance.entity.ClassEntity;
import com.example.attendance.entity.Role;
import com.example.attendance.entity.Student;
import com.example.attendance.entity.User;
import com.example.attendance.repository.ClassRepository;
import com.example.attendance.repository.StudentRepository;
import com.example.attendance.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private ClassRepository classRepository;

    @Autowired
    private StudentRepository studentRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("users", userService.findAllUsers());
        model.addAttribute("classes", classRepository.findAll());
        model.addAttribute("students", studentRepository.findAll());
        return "admin/dashboard";
    }

    // User Management
    @PostMapping("/users/add")
    public String addUser(@RequestParam String username, @RequestParam String password, @RequestParam String email,
            @RequestParam Role role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password); // Should be encoded
        user.setEmail(email);
        user.setRole(role);
        userService.saveUser(user);
        return "redirect:/admin/dashboard";
    }

    // Class Management
    @PostMapping("/classes/add")
    public String addClass(@RequestParam String name, @RequestParam Long teacherId) {
        ClassEntity classEntity = new ClassEntity();
        classEntity.setName(name);

        User teacher = userService.findAllUsers().stream()
                .filter(u -> u.getId().equals(teacherId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Teacher not found"));

        classEntity.setTeacher(teacher);
        classRepository.save(classEntity);
        return "redirect:/admin/dashboard";
    }

    // Student Management
    @PostMapping("/students/add")
    public String addStudent(@RequestParam String name, @RequestParam String email, @RequestParam Long classId) {
        Student student = new Student();
        student.setName(name);
        student.setEmail(email);
        student.setClassEntity(
                classRepository.findById(classId).orElseThrow(() -> new IllegalArgumentException("Class not found")));
        studentRepository.save(student);
        return "redirect:/admin/dashboard";
    }
}
