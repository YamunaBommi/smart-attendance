package com.yamuna.smartAttendance.controller;

import com.yamuna.smartAttendance.dto.SessionResponse;
import com.yamuna.smartAttendance.dto.StartSessionRequest;
import com.yamuna.smartAttendance.service.ClassSessionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sessions")
public class ClassSessionController {

    private final ClassSessionService sessionService;

    public ClassSessionController(ClassSessionService sessionService) {
        this.sessionService = sessionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SessionResponse start(@Valid @RequestBody StartSessionRequest request,
                                 Authentication authentication) {
        Long teacherId = (Long) authentication.getPrincipal();
        return sessionService.startSession(teacherId, request);
    }

    @PutMapping("/{id}/end")
    public SessionResponse end(@PathVariable Long id, Authentication authentication) {
        return sessionService.endSession(id, (Long) authentication.getPrincipal());
    }

    @GetMapping("/{id}")
    public SessionResponse get(@PathVariable Long id) {
        return sessionService.getSession(id);
    }

    @GetMapping("/course/{courseId}")
    public List<SessionResponse> getByCourse(@PathVariable Long courseId) {
        return sessionService.getSessionsByCourse(courseId);
    }

    @GetMapping("/{id}/qr")
    public Map<String, Object> getQr(@PathVariable Long id, Authentication authentication) {
        return sessionService.getQr(id, (Long) authentication.getPrincipal());
    }
}