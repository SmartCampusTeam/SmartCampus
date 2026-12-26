package com.ecole.reservation.service;

import com.ecole.reservation.domain.Utilisateur;
import com.ecole.reservation.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

@Service
@Profile("!k8s-demo")
@RequiredArgsConstructor
public class StudentSsoService {

    private static final String CONSUME_TICKET_SQL = """
            UPDATE public.smartcampus_sso_ticket
            SET consumed_at = CURRENT_TIMESTAMP
            WHERE ticket_hash = ?
              AND audience = 'student'
              AND consumed_at IS NULL
              AND expires_at > CURRENT_TIMESTAMP
            RETURNING email
            """;

    private final JdbcTemplate jdbcTemplate;
    private final UtilisateurRepository utilisateurRepository;

    public Utilisateur consume(String ticket) {
        if (ticket == null || !ticket.matches("[A-Za-z0-9_-]{43}")) {
            throw invalidTicket();
        }

        String email = jdbcTemplate.query(
                CONSUME_TICKET_SQL,
                resultSet -> resultSet.next() ? resultSet.getString("email") : null,
                hash(ticket)
        );
        if (email == null) {
            throw invalidTicket();
        }

        return utilisateurRepository.findByEmailIgnoreCase(email)
                .filter(Utilisateur::isActive)
                .filter(user -> List.of("ETUDIANT", "ETUDIANT_RESPONSABLE")
                        .contains(user.getRole()))
                .orElseThrow(StudentSsoService::invalidTicket);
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
