package com.smartcampus.controller;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AccessController {

    @GetMapping("/auth/me")
    public Map<String, Object> me(
            @AuthenticationPrincipal Jwt jwt) {

        return Map.of(
            "email", jwt.getSubject(),
            "roles", jwt.getClaimAsStringList("roles")
        );
    }

    @GetMapping("/admin/check")
    public String admin() {
        return "Bienvenue dans espace administrateur";
    }

    @GetMapping("/enseignant/check")
    public String enseignant() {
        return "Bienvenue dans espace enseignant";
    }

    @GetMapping("/etudiant/check")
    public String etudiant() {
        return "Bienvenue dans espace etudiant";
    }
}