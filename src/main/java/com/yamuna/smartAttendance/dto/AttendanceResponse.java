package com.yamuna.smartAttendance.dto;

import com.yamuna.smartAttendance.entity.AttendanceStatus;

import java.time.LocalDateTime;

public record AttendanceResponse(
        Long id,
        Long studentId,
        String studentName,
        Long sessionId,
        AttendanceStatus status,
        LocalDateTime markedAt
) {}