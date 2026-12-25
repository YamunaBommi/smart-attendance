package com.yamuna.smartAttendance.repository;

import com.yamuna.smartAttendance.entity.Attendance;
import com.yamuna.smartAttendance.entity.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    boolean existsByStudentIdAndSessionId(Long studentId, Long sessionId);

    List<Attendance> findBySessionId(Long sessionId);

    long countByStudentIdAndSessionCourseIdAndStatus(Long studentId, Long courseId, AttendanceStatus status);
}