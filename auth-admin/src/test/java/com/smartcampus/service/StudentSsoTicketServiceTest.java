package com.smartcampus.service;

import com.smartcampus.dto.StudentSsoTicketResponse;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import static org.assertj.core.api.Assertions.assertThat;

class StudentSsoTicketServiceTest {

    @Test
    void issuesAnOpaqueTicketAndStoresOnlyItsHash() {
        DriverManagerDataSource dataSource =
                new DriverManagerDataSource("jdbc:h2:mem:sso-ticket;MODE=PostgreSQL;DB_CLOSE_DELAY=-1");
        dataSource.setDriverClassName("org.h2.Driver");
        JdbcTemplate jdbc = new JdbcTemplate(dataSource);
        jdbc.execute("""
                CREATE TABLE public.smartcampus_sso_ticket (
                    ticket_hash CHAR(64) PRIMARY KEY,
                    email VARCHAR(255) NOT NULL,
                    audience VARCHAR(20) NOT NULL,
                    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
                    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
                    consumed_at TIMESTAMP WITH TIME ZONE
                )
                """);
        StudentSsoTicketService service =
                new StudentSsoTicketService(jdbc, "http://localhost:8084/sso/consume","http://localhost:8085/sso/consume");

        StudentSsoTicketResponse response = service.issue("amine@ecole.ma");

        assertThat(response.targetUrl()).isEqualTo("http://localhost:8084/sso/consume");
        assertThat(response.ticket()).matches("[A-Za-z0-9_-]{43}");
        String storedHash = jdbc.queryForObject(
                "SELECT ticket_hash FROM public.smartcampus_sso_ticket",
                String.class
        );
        assertThat(storedHash)
                .matches("[0-9a-f]{64}")
                .isNotEqualTo(response.ticket());
        assertThat(jdbc.queryForObject(
                "SELECT email FROM public.smartcampus_sso_ticket",
                String.class
        )).isEqualTo("amine@ecole.ma");
        assertThat(jdbc.queryForObject(
        "SELECT audience FROM public.smartcampus_sso_ticket",
        String.class
)).isEqualTo("student");
    }
}
