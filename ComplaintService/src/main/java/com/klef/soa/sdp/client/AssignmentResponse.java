package com.klef.soa.sdp.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AssignmentResponse {

    private Long id;
    private Long complaintId;
    private Long departmentId;
    private Long assignedTo;
    private Long assignedBy;
    private String assignmentStatus;
    private LocalDateTime assignedAt;
    private LocalDateTime completedAt;
    private String remarks;
}
