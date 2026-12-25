package com.yamuna.smartAttendance.service;

import com.yamuna.smartAttendance.dto.CourseResponse;
import com.yamuna.smartAttendance.dto.CreateCourseRequest;
import com.yamuna.smartAttendance.entity.Course;
import com.yamuna.smartAttendance.entity.Role;
import com.yamuna.smartAttendance.entity.User;
import com.yamuna.smartAttendance.exception.CourseAlreadyExistsException;
import com.yamuna.smartAttendance.exception.CourseNotFoundException;
import com.yamuna.smartAttendance.exception.InvalidTeacherException;
import com.yamuna.smartAttendance.exception.UserNotFoundException;
import com.yamuna.smartAttendance.repository.CourseRepository;
import com.yamuna.smartAttendance.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    public CourseService(CourseRepository courseRepository, UserRepository userRepository) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
    }

    public CourseResponse createCourse(CreateCourseRequest request) {
        if (courseRepository.existsByCode(request.code())) {
            throw new CourseAlreadyExistsException(request.code());
        }

        User teacher = userRepository.findById(request.teacherId())
                .orElseThrow(() -> new UserNotFoundException(request.teacherId()));

        if (teacher.getRole() != Role.TEACHER) {
            throw new InvalidTeacherException(teacher.getId());
        }

        Course course = new Course();
        course.setCode(request.code());
        course.setName(request.name());
        course.setTeacher(teacher);

        return toResponse(courseRepository.save(course));
    }

    public List<CourseResponse> getCourses() {
        return courseRepository.findAll().stream().map(this::toResponse).toList();
    }

    public CourseResponse getCourseById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new CourseNotFoundException(id));
        return toResponse(course);
    }

    private CourseResponse toResponse(Course course) {
        return new CourseResponse(
                course.getId(),
                course.getCode(),
                course.getName(),
                course.getTeacher().getId(),
                course.getTeacher().getName()
        );
    }
}