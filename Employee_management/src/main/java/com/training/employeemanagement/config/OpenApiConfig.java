package com.training.employeemanagement.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "Employee Management API",
        version = "1.0",
        description = "Beginner Spring Boot employee management CRUD API"
))
public class OpenApiConfig {
}
