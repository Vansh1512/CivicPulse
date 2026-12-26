package com.civicpulse.user.dto;
import com.civicpulse.user.entity.User;
import java.time.OffsetDateTime;
public record UserResponse(Long id,String fullName,String email,String phone,String role,String departmentName,boolean active,OffsetDateTime createdAt) { public static UserResponse from(User u){return new UserResponse(u.getId(),u.getFullName(),u.getEmail(),u.getPhone(),u.getRole().name(),u.getDepartmentName(),u.isActive(),u.getCreatedAt());} }
