package com.yamuna.smartAttendance.dto;

import com.yamuna.smartAttendance.entity.Role;

public record LoginResponse(
        String token,
        Long userId,
        String name,
        Role role
) {}