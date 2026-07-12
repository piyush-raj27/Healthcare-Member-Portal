package com.healthcare.portal.controller;

import com.healthcare.portal.entity.Role;
import com.healthcare.portal.entity.User;
import com.healthcare.portal.repository.UserRepository;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/** Admin-only endpoints: user/account management for the portal. */
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/users")
    public ResponseEntity<List<UserSummary>> listUsers() {
        List<UserSummary> summaries = userRepository.findAll().stream()
                .map(u -> new UserSummary(u.getId(), u.getUsername(), u.getFullName(), u.getRole().name(), u.isEnabled()))
                .toList();
        return ResponseEntity.ok(summaries);
    }

    @PostMapping("/users")
    public ResponseEntity<UserSummary> createUser(@RequestBody NewUserRequest request) {
        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .role(Role.valueOf(request.getRole().toUpperCase()))
                .enabled(true)
                .build();
        User saved = userRepository.save(user);
        return ResponseEntity.ok(new UserSummary(saved.getId(), saved.getUsername(), saved.getFullName(),
                saved.getRole().name(), saved.isEnabled()));
    }

    public record UserSummary(Long id, String username, String fullName, String role, boolean enabled) {}

    @Data
    public static class NewUserRequest {
        private String username;
        private String password;
        private String fullName;
        private String role;
    }
}
