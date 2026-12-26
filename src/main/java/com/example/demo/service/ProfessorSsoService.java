package com.example.demo.service;

import com.example.demo.entity.Utilisateur;
import com.example.demo.repository.UtilisateurRepository;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class ProfessorSsoService {

    private static final String CONSUME_TICKET_SQL = """
            UPDATE public.smartcampus_sso_ticket
            SET consumed_at = CURRENT_TIMESTAMP
            WHERE ticket_hash = ?
              AND audience = 'professor'
              AND consumed_at IS NULL
              AND expires_at > CURRENT_TIMESTAMP
            RETURNING email
            """;

    private final JdbcTemplate jdbcTemplate;
    private final UtilisateurRepository utilisateurRepository;

    public ProfessorSsoService(
            JdbcTemplate jdbcTemplate,
            UtilisateurRepository utilisateurRepository) {
        this.jdbcTemplate = jdbcTemplate;
        this.utilisateurRepository = utilisateurRepository;
    }

    public Utilisateur consume(String ticket) {
        if (ticket == null || !ticket.matches("[A-Za-z0-9_-]{43}")) {
            throw invalidTicket();
        }

        String email = jdbcTemplate.query(
                CONSUME_TICKET_SQL,
                resultSet -> resultSet.next()
                        ? resultSet.getString("email")
                        : null,
                hash(ticket)
        );

        if (email == null) {
            throw invalidTicket();
        }

        return utilisateurRepository.findByEmail(email)
                .filter(Utilisateur::isActif)
                .filter(user -> user.getRole() == Utilisateur.Role.ENSEIGNANT)
                .orElseThrow(ProfessorSsoService::invalidTicket);
    }

    private static ResponseStatusException invalidTicket() {
        return new ResponseStatusException(
                HttpStatus.UNAUTHORIZED,
                "Le lien de connexion est invalide ou expiré. Recommencez depuis SmartCampus."
        );
    }

    private static String hash(String ticket) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(ticket.getBytes(StandardCharsets.US_ASCII));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }
}