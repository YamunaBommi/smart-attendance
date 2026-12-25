package com.yamuna.smartAttendance.repository;

import com.yamuna.smartAttendance.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {

    boolean existsByCode(String code);
}