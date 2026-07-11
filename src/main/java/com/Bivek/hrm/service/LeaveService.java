package com.Bivek.hrm.service;

import com.Bivek.hrm.dto.request.LeaveRequest;
import com.Bivek.hrm.dto.response.LeaveResponse;
import com.Bivek.hrm.entity.Employee;
import com.Bivek.hrm.entity.Leave;
import com.Bivek.hrm.exception.ResourceNotFoundException;
import com.Bivek.hrm.repository.EmployeeRepository;
import com.Bivek.hrm.repository.LeaveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRepository leaveRepository;
    private final EmployeeRepository employeeRepository;

    public Page<LeaveResponse> getAllLeaves(Pageable pageable) {
        return leaveRepository.findAll(pageable).map(this::toResponse);
    }

    public LeaveResponse getLeaveById(Long id) {
        return toResponse(findById(id));
    }

    public LeaveResponse createLeave(LeaveRequest request) {
        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + request.getEmployeeId()));

        Leave leave = new Leave();
        leave.setLeaveType(Leave.LeaveType.valueOf(request.getLeaveType()));
        leave.setStartDate(request.getStartDate());
        leave.setEndDate(request.getEndDate());
        leave.setReason(request.getReason());
        leave.setStatus(Leave.LeaveStatus.PENDING);
        leave.setEmployee(employee);

        return toResponse(leaveRepository.save(leave));
    }

    public LeaveResponse updateLeave(Long id, LeaveRequest request) {
        Leave leave = findById(id);

        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + request.getEmployeeId()));

        leave.setLeaveType(Leave.LeaveType.valueOf(request.getLeaveType()));
        leave.setStartDate(request.getStartDate());
        leave.setEndDate(request.getEndDate());
        leave.setReason(request.getReason());
        leave.setEmployee(employee);

        return toResponse(leaveRepository.save(leave));
    }

    public LeaveResponse updateStatus(Long id, String status) {
        Leave leave = findById(id);
        leave.setStatus(Leave.LeaveStatus.valueOf(status));
        return toResponse(leaveRepository.save(leave));
    }

    public void deleteLeave(Long id) {
        leaveRepository.delete(findById(id));
    }

    public List<LeaveResponse> getLeavesByEmployee(Long employeeId) {
        return leaveRepository.findByEmployee_EmployeeId(employeeId)
                .stream().map(this::toResponse).toList();
    }

    public List<LeaveResponse> getLeavesByStatus(String status) {
        return leaveRepository.findByStatus(Leave.LeaveStatus.valueOf(status))
                .stream().map(this::toResponse).toList();
    }

    private Leave findById(Long id) {
        return leaveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Leave not found with id: " + id));
    }

    private LeaveResponse toResponse(Leave leave) {
        LeaveResponse response = new LeaveResponse();
        response.setLeaveId(leave.getLeaveId());
        response.setLeaveType(leave.getLeaveType().name());
        response.setStartDate(leave.getStartDate());
        response.setEndDate(leave.getEndDate());
        response.setReason(leave.getReason());
        response.setStatus(leave.getStatus().name());
        response.setEmployeeName(leave.getEmployee().getName());
        return response;
    }
}