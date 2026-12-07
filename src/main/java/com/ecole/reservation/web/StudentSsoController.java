package com.ecole.reservation.web;

import com.ecole.reservation.domain.Utilisateur;
import com.ecole.reservation.service.StudentSsoService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;

@Controller
@Profile("!k8s-demo")
@RequiredArgsConstructor
public class StudentSsoController {

    private final StudentSsoService studentSsoService;
    private final UserDetailsService userDetailsService;

    @Value("${smartcampus.sso.trusted-origin:http://localhost:8083}")
    private String trustedOrigin;

    @Value("${smartcampus.sso.login-url:http://localhost:8083/}")
    private String loginUrl;

    @GetMapping("/login")
    public String redirectToCentralLogin() {
        return "redirect:" + loginUrl;
    }

    @PostMapping("/sso/consume")
    public ResponseEntity<Void> consumeTicket(
            @RequestParam String ticket,
            @RequestHeader(value = HttpHeaders.ORIGIN, required = false) String origin,
            HttpServletRequest request,
            HttpServletResponse response) {
        if (!trustedOrigin.equals(origin)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Origine non autorisée.");
        }

        Utilisateur utilisateur = studentSsoService.consume(ticket);
        UserDetails userDetails;
        try {
            userDetails = userDetailsService.loadUserByUsername(utilisateur.getEmail());
        } catch (UsernameNotFoundException exception) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Compte étudiant indisponible.");
        }

        Authentication authentication = UsernamePasswordAuthenticationToken.authenticated(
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
        return ResponseEntity.status(HttpStatus.SEE_OTHER)
                .header(HttpHeaders.LOCATION, URI.create("/etudiant/dashboard").toString())
                .build();
    }
}
