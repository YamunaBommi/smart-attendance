package com.yamuna.smartAttendance.service;

import com.yamuna.smartAttendance.config.JwtService;
import com.yamuna.smartAttendance.dto.LoginRequest;
import com.yamuna.smartAttendance.dto.LoginResponse;
import com.yamuna.smartAttendance.entity.User;
import com.yamuna.smartAttendance.exception.InvalidCredentialsException;
import com.yamuna.smartAttendance.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(InvalidCredentialsException::new);

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        return new LoginResponse(
                jwtService.generateToken(user),
                user.getId(),
                user.getName(),
                user.getRole()
        );
    }
}