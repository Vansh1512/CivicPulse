package com.civicpulse.auth.dto;
import jakarta.validation.constraints.*;
public record RegisterRequest(@NotBlank @Size(max=120) String fullName,@NotBlank @Email @Size(max=180) String email,@NotBlank @Pattern(regexp="^[0-9+() -]{8,20}$") String phone,@NotBlank @Size(min=8,max=72) String password) {}
