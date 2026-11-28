package com.klef.soa.sdp.service;

import com.klef.soa.sdp.dto.AssignmentRequest;
import com.klef.soa.sdp.dto.AssignmentResponse;
import com.klef.soa.sdp.dto.DepartmentRequest;
import com.klef.soa.sdp.dto.DepartmentResponse;

import java.util.List;

public interface AssignmentService {

    DepartmentResponse addDepartment(DepartmentRequest departmentRequest);

    List<DepartmentResponse> getAllDepartments();

    DepartmentResponse getDepartmentById(Long id);

    DepartmentResponse updateDepartment(Long id, DepartmentRequest departmentRequest);

    void deleteDepartment(Long id);

    AssignmentResponse addAssignment(AssignmentRequest assignmentRequest);

    List<AssignmentResponse> getAllAssignments();

    AssignmentResponse getAssignmentById(Long id);

    AssignmentResponse updateAssignment(Long id, AssignmentRequest assignmentRequest);

    void deleteAssignment(Long id);

    List<AssignmentResponse> getAssignmentsByComplaintId(Long complaintId);

    List<AssignmentResponse> getAssignmentsByDepartmentId(Long departmentId);
}
