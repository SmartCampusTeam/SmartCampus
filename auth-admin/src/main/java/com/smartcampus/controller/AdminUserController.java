package com.smartcampus.controller;

import com.smartcampus.dto.AdminDtos.*;
import com.smartcampus.service.AdminUserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final AdminUserService adminUserService;

    public AdminUserController(
            AdminUserService adminUserService) {

        this.adminUserService = adminUserService;
    }

    @GetMapping
    public List<UserResponse> getAllUsers() {

        return adminUserService.getAllUsers();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(
            @Valid @RequestBody
            CreateUserRequest request) {

        return adminUserService.createUser(request);
    }

    @PatchMapping("/{id}/status")
    public UserResponse updateStatus(
            @PathVariable("id") Long id,
            @Valid @RequestBody
            UpdateStatusRequest request) {

        return adminUserService.updateStatus(
            id, request.active()
        );
    }
}