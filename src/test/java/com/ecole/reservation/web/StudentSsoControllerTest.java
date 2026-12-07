package com.ecole.reservation.web;

import com.ecole.reservation.domain.Utilisateur;
import com.ecole.reservation.service.StudentSsoService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StudentSsoControllerTest {

    @Test
    void consumesTicketIntoStudentSessionAndRedirectsToDashboard() {
        StudentSsoService ssoService = mock(StudentSsoService.class);
        UserDetailsService userDetailsService = mock(UserDetailsService.class);
        StudentSsoController controller =
                new StudentSsoController(ssoService, userDetailsService);
        ReflectionTestUtils.setField(controller, "trustedOrigin", "http://localhost:8083");

        Utilisateur student = new Utilisateur(
                20L,
                "amine@ecole.ma",
                "{bcrypt}encoded",
                "ETUDIANT_RESPONSABLE",
                true
        );
        var principal = User.withUsername(student.getEmail())
                .password("{bcrypt}encoded")
                .roles("ETUDIANT")
                .build();
        when(ssoService.consume("ticket")).thenReturn(student);
        when(userDetailsService.loadUserByUsername(student.getEmail())).thenReturn(principal);

        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        var result = controller.consumeTicket(
                "ticket",
                "http://localhost:8083",
                request,
                response
        );

        assertThat(result.getStatusCode()).isEqualTo(HttpStatus.SEE_OTHER);
        assertThat(result.getHeaders().getLocation()).hasToString("/etudiant/dashboard");
        SecurityContext context = (SecurityContext) request.getSession(false)
                .getAttribute("SPRING_SECURITY_CONTEXT");
        assertThat(context.getAuthentication().getName()).isEqualTo("amine@ecole.ma");
        assertThat(context.getAuthentication().getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_ETUDIANT");
    }

    @Test
    void rejectsTicketsPostedFromAnUntrustedOrigin() {
        StudentSsoService ssoService = mock(StudentSsoService.class);
        StudentSsoController controller = new StudentSsoController(
                ssoService,
                mock(UserDetailsService.class)
        );
        ReflectionTestUtils.setField(controller, "trustedOrigin", "http://localhost:8083");

        assertThatThrownBy(() -> controller.consumeTicket(
                "ticket",
                "http://attacker.example",
                new MockHttpServletRequest(),
                new MockHttpServletResponse()
        ))
                .isInstanceOf(ResponseStatusException.class)
                .extracting("statusCode")
                .isEqualTo(HttpStatus.FORBIDDEN);

        verify(ssoService, never()).consume("ticket");
    }
}
