package com.smartcampus.service;

import com.smartcampus.dto.AdminDtos.*;
import com.smartcampus.entity.AppUser;
import com.smartcampus.entity.Role;
import com.smartcampus.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Locale;
import java.nio.charset.StandardCharsets;

@Service
public class AdminUserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Cette adresse email existe deja"
            );
        }

        if (request.password()
                .getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Mot de passe trop long"
            );
        }

        AppUser user = new AppUser(
            request.fullName().trim(),
            email,
            passwordEncoder.encode(request.password()),
            request.role()
        );

        try {
            return toResponse(
                userRepository.saveAndFlush(user)
            );
        } catch (DataIntegrityViolationException e) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Impossible de creer ce compte"
            );
        }
    }

    @Transactional
    public UserResponse updateStatus(Long id, boolean active) {

        AppUser user = userRepository.findById(id)
                .orElseThrow(() ->
                    new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Utilisateur introuvable"
                    )
                );

        if (user.getRole() == Role.ADMIN && !active) {
            throw new ResponseStatusException(
                HttpStatus.FORBIDDEN,
                "Desactivation admin interdite"
            );
        }

        user.setActive(active);

        return toResponse(userRepository.save(user));
    }

    private UserResponse toResponse(AppUser user) {
        return new UserResponse(
            user.getId(),
            user.getFullName(),
            user.getEmail(),
            user.getRole().name(),
            user.isActive()
        );
    }
}