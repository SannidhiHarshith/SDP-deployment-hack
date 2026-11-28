package com.klef.soa.sdp.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentRequest {

    private Long complaintId;
    private Long departmentId;
    private Long assignedTo;
    private Long assignedBy;
    private String assignmentStatus;
    private String remarks;
}
