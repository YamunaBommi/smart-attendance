package com.yamuna.smartAttendance.service;

import com.yamuna.smartAttendance.config.QrCodeService;
import com.yamuna.smartAttendance.dto.SessionResponse;
import com.yamuna.smartAttendance.dto.StartSessionRequest;
import com.yamuna.smartAttendance.entity.ClassSession;
import com.yamuna.smartAttendance.entity.Course;
import com.yamuna.smartAttendance.exception.CourseNotFoundException;
import com.yamuna.smartAttendance.exception.NotCourseTeacherException;
import com.yamuna.smartAttendance.exception.SessionAlreadyEndedException;
import com.yamuna.smartAttendance.exception.SessionNotFoundException;
import com.yamuna.smartAttendance.repository.ClassSessionRepository;
import com.yamuna.smartAttendance.repository.CourseRepository;
import org.springframework.stereotype.Service;
import com.yamuna.smartAttendance.entity.AttendanceStatus;
import com.yamuna.smartAttendance.entity.Enrollment;
import com.yamuna.smartAttendance.repository.AttendanceRepository;
import com.yamuna.smartAttendance.repository.EnrollmentRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ClassSessionService {
    private static final double MIN_PERCENTAGE = 75.0;

    private final ClassSessionRepository sessionRepository;
    private final CourseRepository courseRepository;
    private final QrCodeService qrCodeService;
    private final EnrollmentRepository enrollmentRepository;
    private final AttendanceRepository attendanceRepository;
    private final EmailService emailService;

    public ClassSessionService(ClassSessionRepository sessionRepository,
                               CourseRepository courseRepository,
                               QrCodeService qrCodeService,
                               EnrollmentRepository enrollmentRepository,
                               AttendanceRepository attendanceRepository,
                               EmailService emailService) {
        this.sessionRepository = sessionRepository;
        this.courseRepository = courseRepository;
        this.qrCodeService = qrCodeService;
        this.enrollmentRepository = enrollmentRepository;
        this.attendanceRepository = attendanceRepository;
        this.emailService = emailService;
    }
    public SessionResponse startSession(Long teacherId, StartSessionRequest request) {
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new CourseNotFoundException(request.courseId()));

        if (!course.getTeacher().getId().equals(teacherId)) {
            throw new NotCourseTeacherException(teacherId, course.getId());
        }

        ClassSession session = new ClassSession();
        session.setCourse(course);
        session.setStartTime(LocalDateTime.now());
        session.setLatitude(request.latitude());
        session.setLongitude(request.longitude());

        return toResponse(sessionRepository.save(session));
    }


    public SessionResponse getSession(Long id) {
        return toResponse(sessionRepository.findById(id)
                .orElseThrow(() -> new SessionNotFoundException(id)));
    }
    public SessionResponse endSession(Long id, Long teacherId) {
        ClassSession session = sessionRepository.findById(id)
                .orElseThrow(() -> new SessionNotFoundException(id));

        if (!session.getCourse().getTeacher().getId().equals(teacherId)) {
            throw new NotCourseTeacherException(teacherId, session.getCourse().getId());
        }
        // ...the rest stays the same
        if (session.getEndTime() != null) {
            throw new SessionAlreadyEndedException(id);
        }

        session.setEndTime(LocalDateTime.now());
        ClassSession saved = sessionRepository.save(session);

        sendLowAttendanceAlerts(saved.getCourse());
        return toResponse(saved);
    }

    private void sendLowAttendanceAlerts(Course course) {
        long held = sessionRepository.countByCourseIdAndEndTimeIsNotNull(course.getId());
        if (held == 0) {
            return;
        }

        for (Enrollment enrollment : enrollmentRepository.findByCourseId(course.getId())) {
            long attended = attendanceRepository.countByStudentIdAndSessionCourseIdAndStatus(
                    enrollment.getStudent().getId(), course.getId(), AttendanceStatus.PRESENT);
            double percentage = Math.round((attended * 100.0 / held) * 100.0) / 100.0;

            if (percentage < MIN_PERCENTAGE) {
                emailService.sendLowAttendanceAlert(
                        enrollment.getStudent().getEmail(),
                        enrollment.getStudent().getName(),
                        course.getName(),
                        percentage);
            }
        }
    }
    public List<SessionResponse> getSessionsByCourse(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new CourseNotFoundException(courseId);
        }
        return sessionRepository.findByCourseIdOrderByStartTimeDesc(courseId)
                .stream().map(this::toResponse).toList();
    }

    public Map<String, Object> getQr(Long sessionId, Long teacherId) {
        ClassSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new SessionNotFoundException(sessionId));

        if (!session.getCourse().getTeacher().getId().equals(teacherId)) {
            throw new NotCourseTeacherException(teacherId, session.getCourse().getId());
        }
        if (session.getEndTime() != null) {
            throw new SessionAlreadyEndedException(sessionId);
        }

        return Map.of(
                "code", qrCodeService.generateCode(sessionId),
                "expiresInSeconds", qrCodeService.secondsLeftInSlot()
        );
    }

    private SessionResponse toResponse(ClassSession s) {
        return new SessionResponse(
                s.getId(),
                s.getCourse().getId(),
                s.getCourse().getName(),
                s.getStartTime(),
                s.getEndTime(),
                s.getLatitude(),
                s.getLongitude()
        );
    }
}