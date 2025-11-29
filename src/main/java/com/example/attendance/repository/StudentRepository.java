package com.example.attendance.repository;

import com.example.attendance.entity.Student;
import com.example.attendance.entity.ClassEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findByClassEntity(ClassEntity classEntity);
}
