package com.klef.soa.sdp.service;

import com.klef.soa.sdp.dto.ComplaintRequest;
import com.klef.soa.sdp.dto.ComplaintResponse;
import com.klef.soa.sdp.dto.UserRequest;
import com.klef.soa.sdp.dto.UserResponse;

import java.util.List;

public interface ComplaintService {

    ComplaintResponse addComplaint(ComplaintRequest complaintRequest, String authorizationHeader);

    List<ComplaintResponse> getAllComplaints();

    ComplaintResponse getComplaintById(Long id);

    ComplaintResponse updateComplaint(Long id, ComplaintRequest complaintRequest);

    void deleteComplaint(Long id);

    ComplaintResponse updateComplaintStatus(Long id, String status);

    UserResponse registerUser(UserRequest userRequest);

    String loginUser(String email, String password);

    String getAssignmentInfo(Long complaintId);

    com.klef.soa.sdp.client.AssignmentResponse processComplaintAssignment(Long complaintId, Long departmentId, Long assignedTo, Long assignedBy, String assignmentStatus, String remarks);
}
