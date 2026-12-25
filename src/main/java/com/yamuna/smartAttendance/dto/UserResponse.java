package com.yamuna.smartAttendance.dto;

import com.yamuna.smartAttendance.entity.Role;

public record UserResponse(
        Long id,
        String name,
        String email,
        Role role
) {}