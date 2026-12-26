package com.civicpulse.auth.dto;
import com.civicpulse.user.dto.UserResponse;
public record AuthResponse(String token,String tokenType,long expiresIn,UserResponse user) {}
