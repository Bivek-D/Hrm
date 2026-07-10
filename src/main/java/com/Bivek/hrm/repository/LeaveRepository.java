package com.Bivek.hrm.repository;

import com.Bivek.hrm.entity.Leave;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LeaveRepository extends JpaRepository<Leave, Long> {
    List<Leave> findByEmployee_EmployeeId(Long employeeId);

    List<Leave> findByStatus(Leave.LeaveStatus status);
}