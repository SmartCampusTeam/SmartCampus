package com.smartcampus.service;

import com.smartcampus.dto.StudentSsoTicketResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;

@Service
public class StudentSsoTicketService {

    private static final long TICKET_LIFETIME_SECONDS = 60;

    private final JdbcTemplate jdbcTemplate;
    private final String studentPortalUrl;
    private final String professorPortalUrl;
    private final SecureRandom secureRandom = new SecureRandom();

    public StudentSsoTicketService(
            JdbcTemplate jdbcTemplate,
            @Value("${smartcampus.sso.student-portal-url:${SMARTCAMPUS_SSO_STUDENT_PORTAL_URL:http://localhost:8084/sso/consume}}")
            String studentPortalUrl,@Value("${smartcampus.sso.professor-portal-url:${SMARTCAMPUS_SSO_PROFESSOR_PORTAL_URL:http://localhost:8085/sso/consume}}")
String professorPortalUrl) {
        this.jdbcTemplate = jdbcTemplate;
        this.studentPortalUrl = studentPortalUrl;
        this.professorPortalUrl = professorPortalUrl;
    }

   public StudentSsoTicketResponse issue(String email) {
    return issue(email, "student", studentPortalUrl);
}

public StudentSsoTicketResponse issueProfessor(String email) {
    return issue(email, "professor", professorPortalUrl);
}

private StudentSsoTicketResponse issue(
        String email, String audience, String targetUrl) {
    byte[] randomBytes = new byte[32];
    secureRandom.nextBytes(randomBytes);
    String ticket = Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(randomBytes);

    Instant now = Instant.now();
    jdbcTemplate.update(
            "DELETE FROM public.smartcampus_sso_ticket "
                    + "WHERE consumed_at IS NOT NULL OR expires_at <= CURRENT_TIMESTAMP"
    );
    jdbcTemplate.update(
            "INSERT INTO public.smartcampus_sso_ticket "
                    + "(ticket_hash, email, created_at, expires_at, audience) "
                    + "VALUES (?, ?, ?, ?, ?)",
            hash(ticket),
            email,
            Timestamp.from(now),
            Timestamp.from(now.plusSeconds(TICKET_LIFETIME_SECONDS)),
            audience
    );

    return new StudentSsoTicketResponse(ticket, targetUrl);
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
