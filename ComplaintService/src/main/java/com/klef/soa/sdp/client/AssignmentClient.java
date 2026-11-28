package com.klef.soa.sdp.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(name = "ASSIGNMENTSERVICE")
public interface AssignmentClient {

    @GetMapping("/assignment/complaint/{complaintId}")
    List<AssignmentResponse> getAssignmentByComplaintId(@PathVariable("complaintId") Long complaintId);

    @PostMapping("/assignment/process")
    AssignmentResponse processAssignment(@RequestBody AssignmentRequest assignmentRequest);
}
