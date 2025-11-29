package com.example.attendance.repository;

import com.example.attendance.entity.Attendance;
import com.example.attendance.entity.ClassEntity;
import com.example.attendance.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    List<Attendance> findByClassEntityAndDate(ClassEntity classEntity, LocalDate date);
    List<Attendance> findByStudent(Student student);
    
    @Query("SELECT count(a) FROM Attendance a WHERE a.student = :student AND a.status = 'PRESENT'")
    long countPresentDays(@Param("student") Student student);

    @Query("SELECT count(a) FROM Attendance a WHERE a.student = :student")
    long countTotalDays(@Param("student") Student student);
}
