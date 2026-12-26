package com.example.demo.controller;

import com.example.demo.entity.Utilisateur;
import com.example.demo.service.ProfessorSsoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;

@Controller
public class ProfessorSsoController {

    private final ProfessorSsoService professorSsoService;
    private final UserDetailsService userDetailsService;

    @Value("${smartcampus.sso.trusted-origin:http://localhost:8083}")
    private String trustedOrigin;

    public ProfessorSsoController(
            ProfessorSsoService professorSsoService,
            UserDetailsService userDetailsService) {
        this.professorSsoService = professorSsoService;
        this.userDetailsService = userDetailsService;
    }

    @PostMapping("/sso/consume")
    public org.springframework.http.ResponseEntity<Void> consumeTicket(
            @RequestParam String ticket,
            @RequestHeader(value = HttpHeaders.ORIGIN, required = false) String origin,
            HttpServletRequest request,
            HttpServletResponse response) {

        if (!trustedOrigin.equals(origin)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Origine non autorisée."
            );
        }

        Utilisateur utilisateur = professorSsoService.consume(ticket);

        UserDetails userDetails;
        try {
            userDetails = userDetailsService.loadUserByUsername(utilisateur.getEmail());
        } catch (UsernameNotFoundException exception) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Compte enseignant indisponible."
            );
        }

        Authentication authentication =
                UsernamePasswordAuthenticationToken.authenticated(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);

        if (request.getSession(false) != null) {
            request.changeSessionId();
        }

        HttpSession session = request.getSession(true);
        session.setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY,
                context
        );
        SecurityContextHolder.setContext(context);

        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        response.setHeader(HttpHeaders.PRAGMA, "no-cache");

        return org.springframework.http.ResponseEntity
                .status(HttpStatus.SEE_OTHER)
                .header(HttpHeaders.LOCATION, URI.create("/professeur.html").toString())
                .build();
    }
}