package com.ecole.reservation.service;

import com.ecole.reservation.domain.Utilisateur;
import com.ecole.reservation.repository.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import org.mockito.ArgumentMatchers;

class StudentSsoServiceTest {

    @Test
    void acceptsAValidTicketForAnActiveStudent() {
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        UtilisateurRepository users = mock(UtilisateurRepository.class);
        when(jdbcTemplate.query(
                anyString(),
                ArgumentMatchers.<ResultSetExtractor<String>>any(),
                any(Object[].class)
        )).thenReturn("amine@ecole.ma");
        Utilisateur student = new Utilisateur(
                20L,
                "amine@ecole.ma",
                "{bcrypt}encoded",
                "ETUDIANT_RESPONSABLE",
                true
        );
        when(users.findByEmailIgnoreCase("amine@ecole.ma"))
                .thenReturn(Optional.of(student));

        Utilisateur result = new StudentSsoService(jdbcTemplate, users)
                .consume("A".repeat(43));

        assertThat(result.getEmail()).isEqualTo("amine@ecole.ma");
    }

    @Test
    void rejectsMalformedTicketsBeforeDatabaseAccess() {
        StudentSsoService service = new StudentSsoService(
                mock(JdbcTemplate.class),
                mock(UtilisateurRepository.class)
        );

        assertThatThrownBy(() -> service.consume("not-a-ticket"))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode")
                .isEqualTo(HttpStatus.UNAUTHORIZED);
    }
}
