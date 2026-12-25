package com.yamuna.smartAttendance.service;

import com.yamuna.smartAttendance.config.QrCodeService;
import com.yamuna.smartAttendance.dto.AttendanceResponse;
import com.yamuna.smartAttendance.dto.AttendanceSummaryResponse;
import com.yamuna.smartAttendance.dto.MarkAttendanceRequest;
import com.yamuna.smartAttendance.entity.*;
import com.yamuna.smartAttendance.exception.*;
import com.yamuna.smartAttendance.repository.*;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AttendanceService {

    private static final double MAX_DISTANCE_METRES = 100;
    private static final double MIN_PERCENTAGE = 75.0;

    private final AttendanceRepository attendanceRepository;
    private final UserRepository userRepository;
    private final ClassSessionRepository sessionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final QrCodeService qrCodeService;

    public AttendanceService(AttendanceRepository attendanceRepository,
                             UserRepository userRepository,
                             ClassSessionRepository sessionRepository,
                             EnrollmentRepository enrollmentRepository,
                             CourseRepository courseRepository,
                             QrCodeService qrCodeService) {
        this.attendanceRepository = attendanceRepository;
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.courseRepository = courseRepository;
        this.qrCodeService = qrCodeService;
    }

    public AttendanceResponse mark(Long studentId, MarkAttendanceRequest request) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new UserNotFoundException(studentId));
        if (student.getRole() != Role.STUDENT) {
            throw new InvalidStudentException(student.getId());
        }

        ClassSession session = sessionRepository.findById(request.sessionId())
                .orElseThrow(() -> new SessionNotFoundException(request.sessionId()));
        if (session.getEndTime() != null) {
            throw new SessionEndedException(session.getId());
        }

        if (!qrCodeService.isValid(session.getId(), request.code())) {
            throw new InvalidQrCodeException();
        }

        Long courseId = session.getCourse().getId();
        if (!enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), courseId)) {
            throw new NotEnrolledException(student.getId(), courseId);
        }

        if (attendanceRepository.existsByStudentIdAndSessionId(student.getId(), session.getId())) {
            throw new AlreadyMarkedException(student.getId(), session.getId());
        }

        double distance = distanceInMetres(
                session.getLatitude(), session.getLongitude(),
                request.latitude(), request.longitude());
        if (distance > MAX_DISTANCE_METRES) {
            throw new TooFarException(Math.round(distance));
        }

        Attendance attendance = new Attendance();
        attendance.setStudent(student);
        attendance.setSession(session);
        attendance.setStatus(AttendanceStatus.PRESENT);
        attendance.setMarkedAt(LocalDateTime.now());

        return toResponse(attendanceRepository.save(attendance));
    }

    public AttendanceSummaryResponse getSummary(Long studentId, Long courseId) {
        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new UserNotFoundException(studentId));
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new CourseNotFoundException(courseId));

        if (!enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId)) {
            throw new NotEnrolledException(studentId, courseId);
        }

        long held = sessionRepository.countByCourseIdAndEndTimeIsNotNull(courseId);
        long attended = attendanceRepository.countByStudentIdAndSessionCourseIdAndStatus(
                studentId, courseId, AttendanceStatus.PRESENT);

        double percentage = held == 0 ? 0 : (attended * 100.0) / held;
        percentage = Math.round(percentage * 100.0) / 100.0;

        return new AttendanceSummaryResponse(
                student.getId(), student.getName(),
                course.getId(), course.getName(),
                held, attended, percentage,
                held > 0 && percentage < MIN_PERCENTAGE
        );
    }

    public List<AttendanceResponse> getBySession(Long sessionId) {
        if (!sessionRepository.existsById(sessionId)) {
            throw new SessionNotFoundException(sessionId);
        }
        return attendanceRepository.findBySessionId(sessionId)
                .stream().map(this::toResponse).toList();
    }

    // Haversine formula: distance between two lat/long points on Earth
    private double distanceInMetres(double lat1, double lon1, double lat2, double lon2) {
        final double earthRadius = 6371000;
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return earthRadius * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    }

    private AttendanceResponse toResponse(Attendance a) {
        return new AttendanceResponse(
                a.getId(),
                a.getStudent().getId(),
                a.getStudent().getName(),
                a.getSession().getId(),
                a.getStatus(),
                a.getMarkedAt()
        );
    }
}