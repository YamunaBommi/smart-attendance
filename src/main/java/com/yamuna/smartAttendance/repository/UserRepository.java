package com.yamuna.smartAttendance.repository;

import com.yamuna.smartAttendance.entity.Role;
import com.yamuna.smartAttendance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    List<User> findByRole(Role role);
}