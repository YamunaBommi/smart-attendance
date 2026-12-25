package com.yamuna.smartAttendance.controller;
import com.yamuna.smartAttendance.dto.AttendanceSummaryResponse;
import com.yamuna.smartAttendance.dto.AttendanceResponse;
import com.yamuna.smartAttendance.dto.MarkAttendanceRequest;
import com.yamuna.smartAttendance.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/mark")
    @ResponseStatus(HttpStatus.CREATED)
    public AttendanceResponse mark(@Valid @RequestBody MarkAttendanceRequest request,
                                   Authentication authentication) {
        Long studentId = (Long) authentication.getPrincipal();
        return attendanceService.mark(studentId, request);
    }
    @GetMapping("/session/{sessionId}")
    public List<AttendanceResponse> getBySession(@PathVariable Long sessionId) {
        return attendanceService.getBySession(sessionId);
    }
    @GetMapping("/summary")
    public AttendanceSummaryResponse getSummary(@RequestParam Long courseId,
                                                @RequestParam(required = false) Long studentId,
                                                Authentication authentication) {
        Long loggedInId = (Long) authentication.getPrincipal();
        boolean isStudent = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"));

        // A student always sees their own. Teachers and admins can pass studentId.
        Long target = isStudent ? loggedInId : studentId;
        if (target == null) {
            throw new IllegalArgumentException("studentId is required");
        }
        return attendanceService.getSummary(target, courseId);
    }

}