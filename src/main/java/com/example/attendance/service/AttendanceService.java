package com.example.attendance.service;

import com.example.attendance.entity.Attendance;
import com.example.attendance.entity.ClassEntity;
import com.example.attendance.entity.Student;
import com.example.attendance.repository.AttendanceRepository;
import com.example.attendance.repository.ClassRepository;
import com.example.attendance.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ClassRepository classRepository;

    @Autowired
    private EmailService emailService;

    public void markAttendance(Long classId, Long studentId, LocalDate date, Attendance.Status status) {
        ClassEntity classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new IllegalArgumentException("Class not found"));
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found"));

        Attendance attendance = new Attendance();
        attendance.setClassEntity(classEntity);
        attendance.setStudent(student);
        attendance.setDate(date);
        attendance.setStatus(status);

        attendanceRepository.save(attendance);

        checkAndSendAlert(student);
    }

    private void checkAndSendAlert(Student student) {
        long totalDays = attendanceRepository.countTotalDays(student);
        long presentDays = attendanceRepository.countPresentDays(student);

        if (totalDays > 0) {
            double percentage = (double) presentDays / totalDays * 100;
            if (percentage < 75.0) {
                emailService.sendLowAttendanceAlert(student.getEmail(), student.getName(), percentage);
            }
        }
    }

    public List<Attendance> getAttendanceForClassAndDate(Long classId, LocalDate date) {
        ClassEntity classEntity = classRepository.findById(classId)
                .orElseThrow(() -> new IllegalArgumentException("Class not found"));
        return attendanceRepository.findByClassEntityAndDate(classEntity, date);
    }
}
