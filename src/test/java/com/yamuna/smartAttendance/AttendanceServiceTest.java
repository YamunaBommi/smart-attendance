package com.yamuna.smartAttendance;

import com.yamuna.smartAttendance.config.QrCodeService;
import com.yamuna.smartAttendance.dto.AttendanceSummaryResponse;
import com.yamuna.smartAttendance.dto.MarkAttendanceRequest;
import com.yamuna.smartAttendance.entity.*;
import com.yamuna.smartAttendance.exception.*;
import com.yamuna.smartAttendance.repository.*;
import com.yamuna.smartAttendance.service.AttendanceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AttendanceServiceTest {

    private AttendanceRepository attendanceRepo;
    private UserRepository userRepo;
    private ClassSessionRepository sessionRepo;
    private EnrollmentRepository enrollmentRepo;
    private CourseRepository courseRepo;
    private QrCodeService qr;
    private AttendanceService service;

    private User student;
    private Course course;
    private ClassSession session;

    @BeforeEach
    void setUp() {
        attendanceRepo = mock(AttendanceRepository.class);
        userRepo = mock(UserRepository.class);
        sessionRepo = mock(ClassSessionRepository.class);
        enrollmentRepo = mock(EnrollmentRepository.class);
        courseRepo = mock(CourseRepository.class);
        qr = new QrCodeService("a-test-secret-that-is-at-least-32-characters-long");
        service = new AttendanceService(attendanceRepo, userRepo, sessionRepo,
                enrollmentRepo, courseRepo, qr);

        student = new User();
        student.setId(1L);
        student.setName("Ravi");
        student.setRole(Role.STUDENT);

        course = new Course();
        course.setId(1L);
        course.setName("DBMS");

        session = new ClassSession();
        session.setId(10L);
        session.setCourse(course);
        session.setLatitude(16.5062);
        session.setLongitude(80.6480);

        when(userRepo.findById(1L)).thenReturn(Optional.of(student));
        when(sessionRepo.findById(10L)).thenReturn(Optional.of(session));
        when(courseRepo.findById(1L)).thenReturn(Optional.of(course));
        when(enrollmentRepo.existsByStudentIdAndCourseId(1L, 1L)).thenReturn(true);
        when(attendanceRepo.existsByStudentIdAndSessionId(1L, 10L)).thenReturn(false);
        when(attendanceRepo.save(any(Attendance.class))).thenAnswer(i -> {
            Attendance a = i.getArgument(0);
            a.setId(100L);
            return a;
        });
    }

    private MarkAttendanceRequest request(String code, double lat, double lon) {
        return new MarkAttendanceRequest(10L, code, lat, lon);
    }

    @Test
    void marksPresentWhenEverythingIsValid() {
        var response = service.mark(1L, request(qr.generateCode(10L), 16.5062, 80.6480));
        assertEquals(AttendanceStatus.PRESENT, response.status());
        assertEquals(1L, response.studentId());
    }

    @Test
    void rejectsWrongQrCode() {
        assertThrows(InvalidQrCodeException.class,
                () -> service.mark(1L, request("wrong", 16.5062, 80.6480)));
    }

    @Test
    void rejectsStudentWhoIsTooFar() {
        assertThrows(TooFarException.class,
                () -> service.mark(1L, request(qr.generateCode(10L), 17.3850, 78.4867)));
    }

    @Test
    void rejectsDuplicateAttendance() {
        when(attendanceRepo.existsByStudentIdAndSessionId(1L, 10L)).thenReturn(true);
        assertThrows(AlreadyMarkedException.class,
                () -> service.mark(1L, request(qr.generateCode(10L), 16.5062, 80.6480)));
    }

    @Test
    void rejectsStudentNotEnrolled() {
        when(enrollmentRepo.existsByStudentIdAndCourseId(1L, 1L)).thenReturn(false);
        assertThrows(NotEnrolledException.class,
                () -> service.mark(1L, request(qr.generateCode(10L), 16.5062, 80.6480)));
    }

    @Test
    void rejectsEndedSession() {
        session.setEndTime(java.time.LocalDateTime.now());
        assertThrows(SessionEndedException.class,
                () -> service.mark(1L, request(qr.generateCode(10L), 16.5062, 80.6480)));
    }

    @Test
    void exactly75PercentIsNotBelowThreshold() {
        when(sessionRepo.countByCourseIdAndEndTimeIsNotNull(1L)).thenReturn(4L);
        when(attendanceRepo.countByStudentIdAndSessionCourseIdAndStatus(
                1L, 1L, AttendanceStatus.PRESENT)).thenReturn(3L);

        AttendanceSummaryResponse s = service.getSummary(1L, 1L);
        assertEquals(75.0, s.percentage());
        assertFalse(s.belowThreshold());
    }

    @Test
    void fiftyPercentIsBelowThreshold() {
        when(sessionRepo.countByCourseIdAndEndTimeIsNotNull(1L)).thenReturn(4L);
        when(attendanceRepo.countByStudentIdAndSessionCourseIdAndStatus(
                1L, 1L, AttendanceStatus.PRESENT)).thenReturn(2L);

        AttendanceSummaryResponse s = service.getSummary(1L, 1L);
        assertEquals(50.0, s.percentage());
        assertTrue(s.belowThreshold());
    }

    @Test
    void noClassesHeldMeansZeroAndNotFlagged() {
        when(sessionRepo.countByCourseIdAndEndTimeIsNotNull(1L)).thenReturn(0L);

        AttendanceSummaryResponse s = service.getSummary(1L, 1L);
        assertEquals(0.0, s.percentage());
        assertFalse(s.belowThreshold());
    }
}