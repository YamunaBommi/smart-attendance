package com.yamuna.smartAttendance.repository;

import com.yamuna.smartAttendance.entity.ClassSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClassSessionRepository extends JpaRepository<ClassSession, Long> {

    List<ClassSession> findByCourseIdOrderByStartTimeDesc(Long courseId);

    long countByCourseIdAndEndTimeIsNotNull(Long courseId);
}