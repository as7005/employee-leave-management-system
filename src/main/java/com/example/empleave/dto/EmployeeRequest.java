package com.example.empleave.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record EmployeeRequest(
    @NotBlank String name,
    @NotBlank @Email String email,
    @NotBlank String department,
    @NotBlank String designation
) {}
