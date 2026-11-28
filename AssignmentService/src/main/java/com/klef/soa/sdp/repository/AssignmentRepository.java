package com.klef.soa.sdp.repository;

import com.klef.soa.sdp.entity.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findByComplaintId(Long complaintId);

    List<Assignment> findByDepartmentId(Long departmentId);
}
