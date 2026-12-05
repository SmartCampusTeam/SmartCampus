package com.smartcampus.dto;

import com.smartcampus.entity.Role;
import jakarta.validation.constraints.*;

public class AdminDtos {

    public record CreateUserRequest(

        @NotBlank
        @Size(max = 150)
        String fullName,

        @NotBlank
        @Email
        @Size(max = 254)
        String email,

        @NotBlank
        @Size(min = 12, max = 72)
        String password,

        @NotNull
        Role role

    ) {}

    public record UserResponse(
        Long id,
        String fullName,
        String email,
        String role,
        boolean active
    ) {}

    public record UpdateStatusRequest(
        @NotNull Boolean active
    ) {}
}