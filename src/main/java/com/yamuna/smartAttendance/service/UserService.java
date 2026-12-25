package com.yamuna.smartAttendance.service;

import com.yamuna.smartAttendance.dto.CreateUserRequest;
import com.yamuna.smartAttendance.dto.UserResponse;
import com.yamuna.smartAttendance.entity.Role;
import com.yamuna.smartAttendance.entity.User;
import com.yamuna.smartAttendance.exception.EmailAlreadyExistsException;
import com.yamuna.smartAttendance.exception.UserNotFoundException;
import com.yamuna.smartAttendance.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }
    public UserResponse createUser(CreateUserRequest request) {
        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new EmailAlreadyExistsException(request.email());
        }

        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(request.role());

        return toResponse(userRepository.save(user));
    }

    public List<UserResponse> getUsers(Role role) {
        List<User> users = (role == null)
                ? userRepository.findAll()
                : userRepository.findByRole(role);

        return users.stream().map(this::toResponse).toList();
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        return toResponse(user);
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}