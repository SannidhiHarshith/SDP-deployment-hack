package com.klef.soa.sdp.controller;

import com.klef.soa.sdp.client.AssignmentResponse;
import com.klef.soa.sdp.dto.ComplaintRequest;
import com.klef.soa.sdp.dto.ComplaintResponse;
import com.klef.soa.sdp.dto.UserRequest;
import com.klef.soa.sdp.dto.UserResponse;
import com.klef.soa.sdp.service.ComplaintService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/complaint")
@RequiredArgsConstructor
public class ComplaintController {

    private final ComplaintService complaintService;

    @PostMapping("/add")
    public ResponseEntity<ComplaintResponse> addComplaint(@RequestHeader(value = "Authorization", required = false) String authorization,
                                                        @Valid @RequestBody ComplaintRequest complaintRequest) {
        ComplaintResponse complaint = complaintService.addComplaint(complaintRequest, authorization);
        return new ResponseEntity<>(complaint, HttpStatus.CREATED);
    }

    @GetMapping("/displayall")
    public ResponseEntity<List<ComplaintResponse>> displayAllComplaints() {
        return ResponseEntity.ok(complaintService.getAllComplaints());
    }

    @GetMapping("/display/{id}")
    public ResponseEntity<ComplaintResponse> displayComplaintById(@PathVariable Long id) {
        return ResponseEntity.ok(complaintService.getComplaintById(id));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<ComplaintResponse> updateComplaint(@PathVariable Long id, @Valid @RequestBody ComplaintRequest complaintRequest) {
        return ResponseEntity.ok(complaintService.updateComplaint(id, complaintRequest));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Map<String, String>> deleteComplaint(@PathVariable Long id) {
        complaintService.deleteComplaint(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Complaint deleted successfully");
        return ResponseEntity.ok(response);
    }

    @PutMapping("/status/{id}")
    public ResponseEntity<ComplaintResponse> updateComplaintStatus(@PathVariable Long id, @RequestParam String status) {
        return ResponseEntity.ok(complaintService.updateComplaintStatus(id, status));
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody UserRequest userRequest) {
        return new ResponseEntity<>(complaintService.registerUser(userRequest), HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, String>> login(@RequestParam String email, @RequestParam String password) {
        String token = complaintService.loginUser(email, password);
        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/assignment/{complaintId}")
    public ResponseEntity<String> getAssignmentInfo(@PathVariable Long complaintId) {
        return ResponseEntity.ok(complaintService.getAssignmentInfo(complaintId));
    }

//    @PostMapping("/assignment/process")
//    public ResponseEntity<AssignmentResponse> processComplaintAssignment(
//            @RequestParam Long complaintId,
//            @RequestParam Long departmentId,
//            @RequestParam Long assignedTo,
//            @RequestParam Long assignedBy,
//            @RequestParam String assignmentStatus,
//            @RequestParam(required = false) String remarks) {
//        return ResponseEntity.ok(
//                complaintService.processComplaintAssignment(complaintId, departmentId, assignedTo, assignedBy, assignmentStatus, remarks)
//        );
//    }
}
