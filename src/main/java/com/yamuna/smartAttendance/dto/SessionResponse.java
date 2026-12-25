package com.yamuna.smartAttendance.dto;

import java.time.LocalDateTime;

public record SessionResponse(
        Long id,
        Long courseId,
        String courseName,
        LocalDateTime startTime,
        LocalDateTime endTime,
        Double latitude,
        Double longitude
) {}