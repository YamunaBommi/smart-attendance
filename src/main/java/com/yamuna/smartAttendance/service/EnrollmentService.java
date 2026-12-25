package com.yamuna.smartAttendance.service;

import com.yamuna.smartAttendance.dto.EnrollRequest;
import com.yamuna.smartAttendance.dto.EnrollmentResponse;
import com.yamuna.smartAttendance.entity.Course;
import com.yamuna.smartAttendance.entity.Enrollment;
import com.yamuna.smartAttendance.entity.Role;
import com.yamuna.smartAttendance.entity.User;
import com.yamuna.smartAttendance.exception.AlreadyEnrolledException;
import com.yamuna.smartAttendance.exception.CourseNotFoundException;
import com.yamuna.smartAttendance.exception.InvalidStudentException;
import com.yamuna.smartAttendance.exception.UserNotFoundException;
import com.yamuna.smartAttendance.repository.CourseRepository;
import com.yamuna.smartAttendance.repository.EnrollmentRepository;
import com.yamuna.smartAttendance.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             UserRepository userRepository,
                             CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
    }

    public EnrollmentResponse enroll(EnrollRequest request) {
        User student = userRepository.findById(request.studentId())
                .orElseThrow(() -> new UserNotFoundException(request.studentId()));

        if (student.getRole() != Role.STUDENT) {
            throw new InvalidStudentException(student.getId());
        }

        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new CourseNotFoundException(request.courseId()));

        if (enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), course.getId())) {
            throw new AlreadyEnrolledException(student.getId(), course.getId());
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);

        return toResponse(enrollmentRepository.save(enrollment));
    }

    public List<EnrollmentResponse> getByCourse(Long courseId) {
        if (!courseRepository.existsById(courseId)) {
            throw new CourseNotFoundException(courseId);
        }
        return enrollmentRepository.findByCourseId(courseId).stream().map(this::toResponse).toList();
    }

    public List<EnrollmentResponse> getByStudent(Long studentId) {
        if (!userRepository.existsById(studentId)) {
            throw new UserNotFoundException(studentId);
        }
        return enrollmentRepository.findByStudentId(studentId).stream().map(this::toResponse).toList();
    }

    private EnrollmentResponse toResponse(Enrollment e) {
        return new EnrollmentResponse(
                e.getId(),
                e.getStudent().getId(),
                e.getStudent().getName(),
                e.getCourse().getId(),
                e.getCourse().getName()
        );
    }
}