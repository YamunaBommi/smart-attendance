package com.yamuna.smartAttendance.dto;

import jakarta.validation.constraints.NotNull;

public record StartSessionRequest(
        @NotNull Long courseId,
        @NotNull Double latitude,
        @NotNull Double longitude
) {}