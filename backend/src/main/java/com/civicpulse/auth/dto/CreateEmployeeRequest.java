package com.civicpulse.auth.dto;
import jakarta.validation.constraints.*;
public record CreateEmployeeRequest(@NotBlank @Size(max=120) String fullName,@NotBlank @Email @Size(max=180) String email,@NotBlank @Pattern(regexp="^[0-9+() -]{8,20}$") String phone,@NotBlank @Size(min=12,max=72) String temporaryPassword,@NotBlank @Size(max=120) String departmentName) {}
