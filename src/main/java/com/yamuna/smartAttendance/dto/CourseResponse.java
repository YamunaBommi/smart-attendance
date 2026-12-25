package com.yamuna.smartAttendance.dto;

public record CourseResponse(
        Long id,
        String code,
        String name,
        Long teacherId,
        String teacherName
) {}