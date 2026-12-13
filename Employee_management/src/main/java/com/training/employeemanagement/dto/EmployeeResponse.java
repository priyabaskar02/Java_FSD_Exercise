package com.training.employeemanagement.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeResponse(
        Integer id,
        String firstName,
        String lastName,
        String email,
        String mobileNumber,
        String department,
        String designation,
        BigDecimal salary,
        LocalDate joiningDate
) {
}
