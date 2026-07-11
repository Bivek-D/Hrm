package com.Bivek.hrm.service;

import com.Bivek.hrm.dto.request.TaskRequest;
import com.Bivek.hrm.dto.response.TaskResponse;
import com.Bivek.hrm.entity.Employee;
import com.Bivek.hrm.entity.Task;
import com.Bivek.hrm.exception.ResourceNotFoundException;
import com.Bivek.hrm.repository.EmployeeRepository;
import com.Bivek.hrm.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final EmployeeRepository employeeRepository;

    public Page<TaskResponse> getAllTasks(Pageable pageable) {
        return taskRepository.findAll(pageable).map(this::toResponse);
    }

    public TaskResponse getTaskById(Long id) {
        return toResponse(findById(id));
    }

    public TaskResponse createTask(TaskRequest request) {
        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + request.getEmployeeId()));

        Task task = new Task();
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(Task.TaskPriority.valueOf(request.getPriority()));
        task.setDueDate(request.getDueDate());
        task.setEmployee(employee);
        task.setStatus(Task.TaskStatus.PENDING);

        return toResponse(taskRepository.save(task));
    }

    public TaskResponse updateTask(Long id, TaskRequest request) {
        Task task = findById(id);

        Employee employee = employeeRepository.findById(request.getEmployeeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with id: " + request.getEmployeeId()));

        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        task.setPriority(Task.TaskPriority.valueOf(request.getPriority()));
        task.setDueDate(request.getDueDate());
        task.setEmployee(employee);

        return toResponse(taskRepository.save(task));
    }

    public TaskResponse updateStatus(Long id, String status) {
        Task task = findById(id);
        task.setStatus(Task.TaskStatus.valueOf(status));
        return toResponse(taskRepository.save(task));
    }

    public void deleteTask(Long id) {
        taskRepository.delete(findById(id));
    }

    public List<TaskResponse> getTasksByEmployee(Long employeeId) {
        return taskRepository.findByEmployee_EmployeeId(employeeId)
                .stream().map(this::toResponse).toList();
    }

    public List<TaskResponse> getTasksByStatus(String status) {
        return taskRepository.findByStatus(Task.TaskStatus.valueOf(status))
                .stream().map(this::toResponse).toList();
    }

    private Task findById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Task not found with id: " + id));
    }

    private TaskResponse toResponse(Task task) {
        TaskResponse response = new TaskResponse();
        response.setTaskId(task.getTaskId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setStatus(task.getStatus().name());
        response.setPriority(task.getPriority().name());
        response.setDueDate(task.getDueDate());
        response.setEmployeeName(task.getEmployee().getName());
        return response;
    }
}