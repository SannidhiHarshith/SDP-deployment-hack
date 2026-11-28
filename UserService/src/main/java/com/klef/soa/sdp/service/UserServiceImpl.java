package com.klef.soa.sdp.service;

import com.klef.soa.sdp.dto.LoginRequest;
import com.klef.soa.sdp.dto.RegisterRequest;
import com.klef.soa.sdp.dto.UpdateUserRequest;
import com.klef.soa.sdp.dto.UserResponse;
import com.klef.soa.sdp.entity.Role;
import com.klef.soa.sdp.entity.User;
import com.klef.soa.sdp.exception.ResourceNotFoundException;
import com.klef.soa.sdp.repository.UserRepository;
import com.klef.soa.sdp.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new IllegalArgumentException("User with email already exists");
        }

        Role role = resolveRole(request.getRole());
        if (role == Role.ADMIN || role == Role.MANAGER) {
            throw new IllegalArgumentException("Self-registration cannot assign ADMIN or MANAGER roles");
        }

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .active(true)
                .createdAt(LocalDateTime.now())
                .build();

        User saved = userRepository.save(user);
        log.info("Registered user with email {} and role {}", saved.getEmail(), saved.getRole());
        return mapToResponse(saved);
    }

    @Override
    public String login(LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Invalid email or password"));

        if (!user.isActive()) {
            throw new IllegalArgumentException("Account is inactive");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        return jwtUtil.generateToken(user.getEmail(), user.getRole().name());
    }

    @Override
    public List<UserResponse> displayAll() {
        return userRepository.findAll().stream().map(this::mapToResponse).toList();
    }

    @Override
    public UserResponse displayById(Long id) {
        return mapToResponse(findUserOrThrow(id));
    }

    @Override
    public UserResponse getProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        return mapToResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateUser(Long id, UpdateUserRequest request, String currentEmail) {
        User currentUser = userRepository.findByEmail(currentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));
        User existing = findUserOrThrow(id);

        if (!currentUser.getEmail().equals(existing.getEmail()) && currentUser.getRole() != Role.ADMIN) {
            throw new AccessDeniedException("You cannot update other users");
        }

        if (request.getName() != null) {
            existing.setName(request.getName());
        }
        if (request.getEmail() != null && !request.getEmail().isBlank()) {
            if (userRepository.findByEmail(request.getEmail()).filter(user -> !user.getId().equals(id)).isPresent()) {
                throw new IllegalArgumentException("Email already in use");
            }
            existing.setEmail(request.getEmail());
        }
        if (request.getRole() != null && currentUser.getRole() == Role.ADMIN) {
            existing.setRole(resolveRole(request.getRole().name()));
        }
        if (request.getActive() != null && currentUser.getRole() == Role.ADMIN) {
            existing.setActive(request.getActive());
        }

        return mapToResponse(userRepository.save(existing));
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = findUserOrThrow(id);
        userRepository.delete(user);
    }

    private User findUserOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }

    private Role resolveRole(String roleInput) {
        if (roleInput == null || roleInput.isBlank()) {
            return Role.STUDENT;
        }
        try {
            return Role.valueOf(roleInput.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Invalid role: " + roleInput);
        }
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .active(user.isActive())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
