package com.Bivek.hrm.service;

import com.Bivek.hrm.dto.request.EmployeeRequest;
import com.Bivek.hrm.dto.response.EmployeeResponse;
import com.Bivek.hrm.entity.Employee;
import com.Bivek.hrm.entity.User;
import com.Bivek.hrm.exception.DuplicateResourceException;
import com.Bivek.hrm.exception.ResourceNotFoundException;
import com.Bivek.hrm.repository.EmployeeRepository;
import com.Bivek.hrm.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;

    public Page<EmployeeResponse> getAllEmployees(Pageable pageable) {
        return employeeRepository.findAll(pageable)
                .map(this::toResponse);
    }

    public EmployeeResponse getEmployeeById(Long id) {
        return toResponse(findById(id));
    }

    public EmployeeResponse createEmployee(EmployeeRequest request) {
        if (employeeRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException(
                "Employee already exists with email: " + request.getEmail());
        }

        Employee employee = new Employee();
        mapRequestToEmployee(request, employee);
        return toResponse(employeeRepository.save(employee));
    }

    public EmployeeResponse updateEmployee(Long id, EmployeeRequest request) {
        Employee employee = findById(id);
        mapRequestToEmployee(request, employee);
        return toResponse(employeeRepository.save(employee));
    }

    public void deleteEmployee(Long id) {
        employeeRepository.delete(findById(id));
    }

    public List<EmployeeResponse> getEmployeesByDepartment(String department) {
        return employeeRepository.findByDepartment(department)
                .stream().map(this::toResponse).toList();
    }

    private Employee findById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                    "Employee not found with id: " + id));
    }

    private void mapRequestToEmployee(EmployeeRequest request, Employee employee) {
        employee.setName(request.getName());
        employee.setEmail(request.getEmail());
        employee.setDepartment(request.getDepartment());
        employee.setDesignation(request.getDesignation());
        employee.setPhone(request.getPhone());
        employee.setJoiningDate(
            request.getJoiningDate() != null
                ? request.getJoiningDate()
                : LocalDate.now()
        );

        if (request.getUserId() != null) {
            User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException(
                    "User not found with id: " + request.getUserId()));
            employee.setUser(user);
        }
    }

    public EmployeeResponse toResponse(Employee employee) {
        EmployeeResponse response = new EmployeeResponse();
        response.setEmployeeId(employee.getEmployeeId());
        response.setName(employee.getName());
        response.setEmail(employee.getEmail());
        response.setDepartment(employee.getDepartment());
        response.setDesignation(employee.getDesignation());
        response.setPhone(employee.getPhone());
        response.setJoiningDate(employee.getJoiningDate());
        return response;
    }
}
