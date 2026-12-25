package com.yamuna.smartAttendance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateCourseRequest(
        @NotBlank String code,
        @NotBlank String name,
        @NotNull Long teacherId
) {}