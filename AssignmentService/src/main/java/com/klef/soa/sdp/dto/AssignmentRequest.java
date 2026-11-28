package com.klef.soa.sdp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentRequest {

    @NotNull(message = "Complaint Id is required")
    private Long complaintId;

    @NotNull(message = "Department Id is required")
    private Long departmentId;

    private Long assignedTo;
    private Long assignedBy;

    @NotBlank(message = "Assignment status is required")
    private String assignmentStatus;

    private String remarks;
}
