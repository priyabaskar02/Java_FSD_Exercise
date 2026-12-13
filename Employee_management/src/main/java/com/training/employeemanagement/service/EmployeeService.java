package com.training.employeemanagement.service;

import com.training.employeemanagement.common.exception.DuplicateEmailException;
import com.training.employeemanagement.common.exception.ResourceNotFoundException;
import com.training.employeemanagement.dto.CreateEmployeeRequest;
import com.training.employeemanagement.dto.EmployeeResponse;
import com.training.employeemanagement.dto.UpdateEmployeeRequest;
import com.training.employeemanagement.model.Employee;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class EmployeeService {

    // Temporary in-memory storage. Data is lost when the application stops.
    private final List<Employee> employees = new ArrayList<>();

    private int nextId = 1;

    public EmployeeResponse createEmployee(CreateEmployeeRequest request) {
        String email = normalizeEmail(request.getEmail());

        if (emailExists(email, null)) {
            throw new DuplicateEmailException("An employee with this email already exists");
        }

        Employee employee = new Employee(
                nextId++,
                request.getFirstName().trim(),
                request.getLastName().trim(),
                email,
                request.getMobileNumber(),
                request.getDepartment().trim(),
                request.getDesignation().trim(),
                request.getSalary(),
                request.getJoiningDate()
        );

        employees.add(employee);
        return toResponse(employee);
    }

    public List<EmployeeResponse> getAllEmployees() {
        return employees.stream()
                .map(this::toResponse)
                .toList();
    }

    public List<EmployeeResponse> getEmployeesByDepartment(String department) {
        return employees.stream()
                .filter(employee -> employee.getDepartment().equalsIgnoreCase(department.trim()))
                .map(this::toResponse)
                .toList();
    }

    public EmployeeResponse getEmployeeById(Integer id) {
        return toResponse(findEmployee(id));
    }

    public EmployeeResponse updateEmployee(Integer id, UpdateEmployeeRequest request) {
        Employee employee = findEmployee(id);
        String email = normalizeEmail(request.getEmail());

        if (emailExists(email, id)) {
            throw new DuplicateEmailException("That email is already used by another employee");
        }

        employee.setFirstName(request.getFirstName().trim());
        employee.setLastName(request.getLastName().trim());
        employee.setEmail(email);
        employee.setMobileNumber(request.getMobileNumber());
        employee.setDepartment(request.getDepartment().trim());
        employee.setDesignation(request.getDesignation().trim());
        employee.setSalary(request.getSalary());
        employee.setJoiningDate(request.getJoiningDate());

        return toResponse(employee);
    }

    public void deleteEmployee(Integer id) {
        Employee employee = findEmployee(id);
        employees.remove(employee);
    }

    private Employee findEmployee(Integer id) {
        return employees.stream()
                .filter(employee -> employee.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found with id: " + id));
    }

    // excludeId is null while creating; on update it skips the employee being edited.
    private boolean emailExists(String email, Integer excludeId) {
        return employees.stream()
                .anyMatch(employee -> employee.getEmail().equalsIgnoreCase(email)
                        && (excludeId == null || !employee.getId().equals(excludeId)));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getMobileNumber(),
                employee.getDepartment(),
                employee.getDesignation(),
                employee.getSalary(),
                employee.getJoiningDate()
        );
    }
}
