package com.klef.soa.sdp.controller;

import com.klef.soa.sdp.dto.AssignmentRequest;
import com.klef.soa.sdp.dto.AssignmentResponse;
import com.klef.soa.sdp.dto.DepartmentRequest;
import com.klef.soa.sdp.dto.DepartmentResponse;
import com.klef.soa.sdp.service.AssignmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/assignment")
@RequiredArgsConstructor
public class AssignmentController {

    private final AssignmentService assignmentService;

    @PostMapping("/department/add")
    public ResponseEntity<DepartmentResponse> addDepartment(@Valid @RequestBody DepartmentRequest departmentRequest) {
        DepartmentResponse department = assignmentService.addDepartment(departmentRequest);
        return new ResponseEntity<>(department, HttpStatus.CREATED);
    }

    @GetMapping("/department/displayall")
    public ResponseEntity<List<DepartmentResponse>> displayAllDepartments() {
        return ResponseEntity.ok(assignmentService.getAllDepartments());
    }

    @GetMapping("/department/display/{id}")
    public ResponseEntity<DepartmentResponse> displayDepartmentById(@PathVariable Long id) {
        return ResponseEntity.ok(assignmentService.getDepartmentById(id));
    }

    @PutMapping("/department/update/{id}")
    public ResponseEntity<DepartmentResponse> updateDepartment(@PathVariable Long id, @Valid @RequestBody DepartmentRequest departmentRequest) {
        return ResponseEntity.ok(assignmentService.updateDepartment(id, departmentRequest));
    }

    @DeleteMapping("/department/delete/{id}")
    public ResponseEntity<Map<String, String>> deleteDepartment(@PathVariable Long id) {
        assignmentService.deleteDepartment(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Department deleted successfully");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/add")
    public ResponseEntity<AssignmentResponse> addAssignment(@Valid @RequestBody AssignmentRequest assignmentRequest) {
        AssignmentResponse assignment = assignmentService.addAssignment(assignmentRequest);
        return new ResponseEntity<>(assignment, HttpStatus.CREATED);
    }

    @GetMapping("/displayall")
    public ResponseEntity<List<AssignmentResponse>> displayAllAssignments() {
        return ResponseEntity.ok(assignmentService.getAllAssignments());
    }

    @GetMapping("/display/{id}")
    public ResponseEntity<AssignmentResponse> displayAssignmentById(@PathVariable Long id) {
        return ResponseEntity.ok(assignmentService.getAssignmentById(id));
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<AssignmentResponse> updateAssignment(@PathVariable Long id, @Valid @RequestBody AssignmentRequest assignmentRequest) {
        return ResponseEntity.ok(assignmentService.updateAssignment(id, assignmentRequest));
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Map<String, String>> deleteAssignment(@PathVariable Long id) {
        assignmentService.deleteAssignment(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Assignment deleted successfully");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/process")
    public ResponseEntity<AssignmentResponse> processAssignment(@Valid @RequestBody AssignmentRequest assignmentRequest) {
        AssignmentResponse assignment = assignmentService.addAssignment(assignmentRequest);
        return new ResponseEntity<>(assignment, HttpStatus.CREATED);
    }

    @GetMapping("/complaint/{complaintId}")
    public ResponseEntity<List<AssignmentResponse>> getAssignmentsByComplaintId(@PathVariable Long complaintId) {
        return ResponseEntity.ok(assignmentService.getAssignmentsByComplaintId(complaintId));
    }

    @GetMapping("/department/{departmentId}")
    public ResponseEntity<List<AssignmentResponse>> getAssignmentsByDepartmentId(@PathVariable Long departmentId) {
        return ResponseEntity.ok(assignmentService.getAssignmentsByDepartmentId(departmentId));
    }
}
