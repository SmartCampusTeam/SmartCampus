package com.smartcampus.controller;

import com.smartcampus.dto.StudentSsoTicketResponse;
import com.smartcampus.service.StudentSsoTicketService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
public class StudentSsoController {

    private final StudentSsoTicketService ticketService;

    public StudentSsoController(StudentSsoTicketService ticketService) {
        this.ticketService = ticketService;
    }

    @PostMapping("/student-sso-ticket")
    public StudentSsoTicketResponse issueTicket(
            @AuthenticationPrincipal Jwt jwt) {
        List<String> roles = jwt.getClaimAsStringList("roles");
        if (roles == null || !(roles.contains("ETUDIANT")
                || roles.contains("ETUDIANT_RESPONSABLE"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return ticketService.issue(jwt.getSubject());
    }
}
