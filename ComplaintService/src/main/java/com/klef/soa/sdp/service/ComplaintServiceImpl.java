package com.klef.soa.sdp.service;

import com.klef.soa.sdp.client.AssignmentClient;
import com.klef.soa.sdp.client.UserServiceClient;
import com.klef.soa.sdp.dto.ComplaintRequest;
import com.klef.soa.sdp.dto.ComplaintResponse;
import com.klef.soa.sdp.dto.UserRequest;
import com.klef.soa.sdp.dto.UserResponse;
import com.klef.soa.sdp.entity.Complaint;
import com.klef.soa.sdp.entity.User;
import com.klef.soa.sdp.exception.ResourceNotFoundException;
import com.klef.soa.sdp.repository.ComplaintRepository;
import com.klef.soa.sdp.repository.UserRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ComplaintServiceImpl implements ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final AssignmentClient assignmentClient;
    private final UserServiceClient userServiceClient;
    private final BCryptPasswordEncoder passwordEncoder;
    private final com.klef.soa.sdp.security.JwtUtil jwtUtil;

    @Override
    public ComplaintResponse addComplaint(ComplaintRequest complaintRequest, String authorizationHeader) {
        if (authorizationHeader != null && !authorizationHeader.isBlank()) {
            UserResponse authenticatedUser = userServiceClient.getProfile(authorizationHeader);
            if (authenticatedUser.getId() == null || !authenticatedUser.getId().equals(complaintRequest.getUserId())) {
                throw new IllegalArgumentException("Authenticated user does not match complaint owner");
            }
            if (Boolean.FALSE.equals(authenticatedUser.getActive())) {
                throw new IllegalArgumentException("Authenticated user is inactive");
            }
        }

        Complaint complaint = Complaint.builder()
                .title(complaintRequest.getTitle())
                .description(complaintRequest.getDescription())
                .category(complaintRequest.getCategory())
                .priority(complaintRequest.getPriority())
                .status(complaintRequest.getStatus())
                .userId(complaintRequest.getUserId())
                .remarks(complaintRequest.getRemarks())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Complaint savedComplaint = complaintRepository.save(complaint);
        return mapToComplaintResponse(savedComplaint);
    }

    @Override
    public List<ComplaintResponse> getAllComplaints() {
        return complaintRepository.findAll().stream()
                .map(this::mapToComplaintResponse)
                .collect(Collectors.toList());
    }

    @Override
    public ComplaintResponse getComplaintById(Long id) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + id));
        return mapToComplaintResponse(complaint);
    }

    @Override
    public ComplaintResponse updateComplaint(Long id, ComplaintRequest complaintRequest) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + id));

        complaint.setTitle(complaintRequest.getTitle());
        complaint.setDescription(complaintRequest.getDescription());
        complaint.setCategory(complaintRequest.getCategory());
        complaint.setPriority(complaintRequest.getPriority());
        complaint.setStatus(complaintRequest.getStatus());
        complaint.setUserId(complaintRequest.getUserId());
        complaint.setRemarks(complaintRequest.getRemarks());
        complaint.setUpdatedAt(LocalDateTime.now());

        Complaint updatedComplaint = complaintRepository.save(complaint);
        return mapToComplaintResponse(updatedComplaint);
    }

    @Override
    public void deleteComplaint(Long id) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + id));
        complaintRepository.delete(complaint);
    }

    @Override
    public ComplaintResponse updateComplaintStatus(Long id, String status) {
        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + id));

        complaint.setStatus(status);
        complaint.setUpdatedAt(LocalDateTime.now());

        if ("RESOLVED".equalsIgnoreCase(status)) {
            complaint.setResolvedAt(LocalDateTime.now());
        }

        Complaint updatedComplaint = complaintRepository.save(complaint);
        return mapToComplaintResponse(updatedComplaint);
    }

    @Override
    public UserResponse registerUser(UserRequest userRequest) {
        if (userRepository.findByEmail(userRequest.getEmail()).isPresent()) {
            throw new RuntimeException("User with this email already exists");
        }

        User user = User.builder()
                .name(userRequest.getName())
                .email(userRequest.getEmail())
                .password(passwordEncoder.encode(userRequest.getPassword()))
                .role(userRequest.getRole())
                .active(userRequest.getActive() != null ? userRequest.getActive() : true)
                .createdAt(LocalDateTime.now())
                .build();

        User savedUser = userRepository.save(user);
        return mapToUserResponse(savedUser);
    }

    @Override
    public String loginUser(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Invalid email or password"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new ResourceNotFoundException("Invalid email or password");
        }

        return jwtUtil.generateToken(user.getEmail(), user.getRole());
    }

    @Override
    @CircuitBreaker(name = "assignmentServiceCircuitBreaker", fallbackMethod = "getAssignmentInfoFallback")
    public String getAssignmentInfo(Long complaintId) {
        return assignmentClient.getAssignmentByComplaintId(complaintId).toString();
    }

    @Override
    @CircuitBreaker(name = "assignmentServiceCircuitBreaker", fallbackMethod = "processComplaintAssignmentFallback")
    public com.klef.soa.sdp.client.AssignmentResponse processComplaintAssignment(Long complaintId, Long departmentId, Long assignedTo, Long assignedBy, String assignmentStatus, String remarks) {
        complaintRepository.findById(complaintId)
                .orElseThrow(() -> new ResourceNotFoundException("Complaint not found with id: " + complaintId));

        com.klef.soa.sdp.client.AssignmentRequest assignmentRequest = com.klef.soa.sdp.client.AssignmentRequest.builder()
                .complaintId(complaintId)
                .departmentId(departmentId)
                .assignedTo(assignedTo)
                .assignedBy(assignedBy)
                .assignmentStatus(assignmentStatus)
                .remarks(remarks)
                .build();

        return assignmentClient.processAssignment(assignmentRequest);
    }

    public String getAssignmentInfoFallback(Long complaintId, Throwable throwable) {
        return "Assignment Service is currently unavailable. Please try again later.";
    }

    public com.klef.soa.sdp.client.AssignmentResponse processComplaintAssignmentFallback(Long complaintId, Long departmentId, Long assignedTo, Long assignedBy, String assignmentStatus, String remarks, Throwable throwable) {
        throw new IllegalStateException("Assignment Service is currently unavailable. Please try again later.", throwable);
    }

    private ComplaintResponse mapToComplaintResponse(Complaint complaint) {
        return ComplaintResponse.builder()
                .id(complaint.getId())
                .title(complaint.getTitle())
                .description(complaint.getDescription())
                .category(complaint.getCategory())
                .priority(complaint.getPriority())
                .status(complaint.getStatus())
                .userId(complaint.getUserId())
                .createdAt(complaint.getCreatedAt())
                .updatedAt(complaint.getUpdatedAt())
                .resolvedAt(complaint.getResolvedAt())
                .remarks(complaint.getRemarks())
                .build();
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .active(user.getActive())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
