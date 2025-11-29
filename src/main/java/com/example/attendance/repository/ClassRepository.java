package com.example.attendance.repository;

import com.example.attendance.entity.ClassEntity;
import com.example.attendance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ClassRepository extends JpaRepository<ClassEntity, Long> {
    List<ClassEntity> findByTeacher(User teacher);
}
