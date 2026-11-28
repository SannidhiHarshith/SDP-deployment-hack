package com.klef.soa.sdp.service;

import com.klef.soa.sdp.dto.AssignmentRequest;
import com.klef.soa.sdp.dto.AssignmentResponse;
import com.klef.soa.sdp.dto.DepartmentRequest;
import com.klef.soa.sdp.dto.DepartmentResponse;
import com.klef.soa.sdp.entity.Assignment;
import com.klef.soa.sdp.entity.Department;
import com.klef.soa.sdp.exception.ResourceNotFoundException;
import com.klef.soa.sdp.repository.AssignmentRepository;
import com.klef.soa.sdp.repository.DepartmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AssignmentServiceImpl implements AssignmentService {

    private final DepartmentRepository departmentRepository;
    private final AssignmentRepository assignmentRepository;

    @Override
    public DepartmentResponse addDepartment(DepartmentRequest departmentRequest) {
        Department department = Department.builder()
                .name(departmentRequest.getName())
                .description(departmentRequest.getDescription())
                .managerId(departmentRequest.getManagerId())
                .active(departmentRequest.getActive() != null ? departmentRequest.getActive() : true)
                .createdAt(LocalDateTime.now())
                .build();

        Department saved = departmentRepository.save(department);
        return mapToDepartmentResponse(saved);
    }

    @Override
    public List<DepartmentResponse> getAllDepartments() {
        return departmentRepository.findAll().stream()
                .map(this::mapToDepartmentResponse)
                .collect(Collectors.toList());
    }

    @Override
    public DepartmentResponse getDepartmentById(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
        return mapToDepartmentResponse(department);
    }

    @Override
    public DepartmentResponse updateDepartment(Long id, DepartmentRequest departmentRequest) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));

        department.setName(departmentRequest.getName());
        department.setDescription(departmentRequest.getDescription());
        department.setManagerId(departmentRequest.getManagerId());
        department.setActive(departmentRequest.getActive() != null ? departmentRequest.getActive() : department.getActive());

        Department updated = departmentRepository.save(department);
        return mapToDepartmentResponse(updated);
    }

    @Override
    public void deleteDepartment(Long id) {
        Department department = departmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id: " + id));
        departmentRepository.delete(department);
    }

    @Override
    public AssignmentResponse addAssignment(AssignmentRequest assignmentRequest) {
        Assignment assignment = Assignment.builder()
                .complaintId(assignmentRequest.getComplaintId())
                .departmentId(assignmentRequest.getDepartmentId())
                .assignedTo(assignmentRequest.getAssignedTo())
                .assignedBy(assignmentRequest.getAssignedBy())
                .assignmentStatus(assignmentRequest.getAssignmentStatus())
                .assignedAt(LocalDateTime.now())
                .remarks(assignmentRequest.getRemarks())
                .build();

        Assignment saved = assignmentRepository.save(assignment);
        return mapToAssignmentResponse(saved);
    }

    @Override
    public List<AssignmentResponse> getAllAssignments() {
        return assignmentRepository.findAll().stream()
                .map(this::mapToAssignmentResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AssignmentResponse getAssignmentById(Long id) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id: " + id));
        return mapToAssignmentResponse(assignment);
    }

    @Override
    public AssignmentResponse updateAssignment(Long id, AssignmentRequest assignmentRequest) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id: " + id));

        assignment.setComplaintId(assignmentRequest.getComplaintId());
        assignment.setDepartmentId(assignmentRequest.getDepartmentId());
        assignment.setAssignedTo(assignmentRequest.getAssignedTo());
        assignment.setAssignedBy(assignmentRequest.getAssignedBy());
        assignment.setAssignmentStatus(assignmentRequest.getAssignmentStatus());
        assignment.setRemarks(assignmentRequest.getRemarks());

        if ("COMPLETED".equalsIgnoreCase(assignmentRequest.getAssignmentStatus())) {
            assignment.setCompletedAt(LocalDateTime.now());
        }

        Assignment updated = assignmentRepository.save(assignment);
        return mapToAssignmentResponse(updated);
    }

    @Override
    public void deleteAssignment(Long id) {
        Assignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found with id: " + id));
        assignmentRepository.delete(assignment);
    }

    @Override
    public List<AssignmentResponse> getAssignmentsByComplaintId(Long complaintId) {
        return assignmentRepository.findByComplaintId(complaintId).stream()
                .map(this::mapToAssignmentResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AssignmentResponse> getAssignmentsByDepartmentId(Long departmentId) {
        return assignmentRepository.findByDepartmentId(departmentId).stream()
                .map(this::mapToAssignmentResponse)
                .collect(Collectors.toList());
    }

    private DepartmentResponse mapToDepartmentResponse(Department department) {
        return DepartmentResponse.builder()
                .id(department.getId())
                .name(department.getName())
                .description(department.getDescription())
                .managerId(department.getManagerId())
                .active(department.getActive())
                .createdAt(department.getCreatedAt())
                .build();
    }

    private AssignmentResponse mapToAssignmentResponse(Assignment assignment) {
        return AssignmentResponse.builder()
                .id(assignment.getId())
                .complaintId(assignment.getComplaintId())
                .departmentId(assignment.getDepartmentId())
                .assignedTo(assignment.getAssignedTo())
                .assignedBy(assignment.getAssignedBy())
                .assignmentStatus(assignment.getAssignmentStatus())
                .assignedAt(assignment.getAssignedAt())
                .completedAt(assignment.getCompletedAt())
                .remarks(assignment.getRemarks())
                .build();
    }
}
