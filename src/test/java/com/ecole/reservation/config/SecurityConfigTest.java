package com.ecole.reservation.config;

import com.ecole.reservation.domain.Utilisateur;
import com.ecole.reservation.repository.UtilisateurRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SecurityConfigTest {

    @Test
    void authenticatesStudentUsingRawBcryptFromSharedUtilisateurTable() {
        UtilisateurRepository repository = mock(UtilisateurRepository.class);
        String rawBcrypt = new BCryptPasswordEncoder().encode("student-password");
        when(repository.findByEmailIgnoreCase("amine@ecole.ma"))
                .thenReturn(Optional.of(new Utilisateur(
                        20L,
                        "amine@ecole.ma",
                        rawBcrypt,
                        "ETUDIANT_RESPONSABLE",
                        true
                )));

        SecurityConfig config = new SecurityConfig(repository);
        UserDetailsService userDetailsService = config.userDetailsService();
        UserDetails user = userDetailsService.loadUserByUsername("  AMINE@ECOLE.MA ");

        assertThat(user.getUsername()).isEqualTo("amine@ecole.ma");
        assertThat(user.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_ETUDIANT");
        assertThat(config.passwordEncoder().matches(
                "student-password",
                user.getPassword()
        )).isTrue();
    }

    @Test
    void doesNotAllowAnAdminAccountIntoTheStudentApplication() {
        UtilisateurRepository repository = mock(UtilisateurRepository.class);
        when(repository.findByEmailIgnoreCase("admin@ensa.ma"))
                .thenReturn(Optional.of(new Utilisateur(
                        1L,
                        "admin@ensa.ma",
                        "{bcrypt}encoded",
                        "ADMIN",
                        true
                )));

        UserDetailsService userDetailsService =
                new SecurityConfig(repository).userDetailsService();

        assertThatThrownBy(() ->
                userDetailsService.loadUserByUsername("admin@ensa.ma"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}
