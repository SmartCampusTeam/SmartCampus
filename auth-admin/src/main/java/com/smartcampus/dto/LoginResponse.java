package com.smartcampus.dto;

public record LoginResponse(
    String token,
    String email,
    String fullName,
    String role
) {}