package com.yamuna.smartAttendance.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MarkAttendanceRequest(
        @NotNull Long sessionId,
        @NotBlank String code,
        @NotNull Double latitude,
        @NotNull Double longitude
) {}