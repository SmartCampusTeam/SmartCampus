package com.smartcampus;

import com.smartcampus.entity.AppUser;
import com.smartcampus.entity.Reservation;
import com.smartcampus.entity.Role;
import com.smartcampus.entity.StatutReservation;
import com.smartcampus.repository.UserRepository;
import com.smartcampus.service.ReservationService;
import com.smartcampus.service.StudentReservationService;
import com.smartcampus.repository.RoomRepository;
import com.smartcampus.entity.Room;
import com.smartcampus.dto.ReservationDtos.CreateReservationRequest;
import com.smartcampus.dto.StudentReservationForm;
import java.time.*;
import com.smartcampus.dto.ReservationDtos.Status;
import jakarta.persistence.EntityManager;
import org.springframework.web.server.ResponseStatusException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;
    @Autowired private ReservationService service;
    @Autowired private StudentReservationService studentReservationService;
    @Autowired private RoomRepository rooms;
    @Autowired private AuthenticationManager authenticationManager;

    @Test
    void shouldSaveAndFindUser() {

        BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder();

        String rawPassword = "TestPassword123!";

        AppUser user = new AppUser(
                "Utilisateur Test",
                "test@smartcampus.local",
                encoder.encode(rawPassword),
                Role.ADMIN
        );

        AppUser saved = userRepository.save(user);

        AppUser found = userRepository
                .findByEmail("test@smartcampus.local")
                .orElseThrow();

        assertNotNull(saved.getId());

        assertEquals(Role.ADMIN, found.getRole());

        assertTrue(encoder.matches(
                rawPassword,
                found.getPasswordHash()
        ));

        assertTrue(found.isActive());

        found.setActive(false);
        userRepository.saveAndFlush(found);
        entityManager.clear();
        assertFalse(userRepository.findById(found.getId()).orElseThrow().isActive());
    }

    @Test
    void shouldCreateAndProcessReservations() {
        String email="admin-test@smartcampus.local";
        userRepository.save(new AppUser("Admin Test",email,new BCryptPasswordEncoder().encode("TestPassword123!"),Role.ADMIN));
        Room room=rooms.save(new Room("Test room","A",40));
        LocalDate day=LocalDate.now(ZoneId.of("Africa/Casablanca")).plusDays(1);
        var request=new CreateReservationRequest(room.getId(),day,LocalTime.of(9,0),LocalTime.of(10,0),20,"Test");
        var first=service.create(email,request);
        assertEquals(Status.PENDING,first.status());
        assertEquals(409,assertThrows(ResponseStatusException.class,()->service.create(email,request)).getStatusCode().value());
        assertEquals(Status.APPROVED,service.decide(first.id(),Status.APPROVED,email).status());
        assertEquals(409,assertThrows(ResponseStatusException.class,()->service.create(email,request)).getStatusCode().value());

        var otherSlot = new CreateReservationRequest(
                room.getId(),
                day,
                LocalTime.of(11, 0),
                LocalTime.of(12, 0),
                20,
                "Test");
        var second = service.create(email, otherSlot);
        assertEquals(Status.REJECTED,service.decide(second.id(),Status.REJECTED,email).status());
    }

    @Test
    void shouldCreateStudentReservationUsingSharedUserModel() {
        String email = "student-test@smartcampus.local";
        userRepository.save(new AppUser(
                "Etudiant Test",
                email,
                new BCryptPasswordEncoder().encode("TestPassword123!"),
                Role.ETUDIANT_RESPONSABLE));
        Room room = rooms.save(new Room("Salle étudiant", "A", 30));

        StudentReservationForm form = new StudentReservationForm();
        form.setSalleId(room.getId());
        form.setRaison("Réunion du club");
        form.setDateReservation(LocalDate.now(ZoneId.of("Africa/Casablanca")).plusDays(2));
        form.setHeureDebut(LocalTime.of(9, 0));
        form.setHeureFin(LocalTime.of(10, 0));
        form.setNombreParticipants(12);

        Reservation saved = studentReservationService.create(email, form);

        assertEquals(StatutReservation.EN_ATTENTE, saved.getStatus());
        assertEquals(email, saved.getRequester().getEmail());
    }

    @Test
    void authenticatesLegacyBcryptAndStudentDelegatingPasswords() {
        BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();
        userRepository.save(new AppUser(
                "Admin Legacy",
                "legacy-admin@smartcampus.local",
                bcrypt.encode("AdminPassword123!"),
                Role.ADMIN));
        userRepository.save(new AppUser(
                "Etudiant Legacy",
                "legacy-student@smartcampus.local",
                "{noop}StudentPassword123!",
                Role.ETUDIANT));

        assertTrue(authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        "legacy-admin@smartcampus.local",
                        "AdminPassword123!")).isAuthenticated());
        assertTrue(authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        "legacy-student@smartcampus.local",
                        "StudentPassword123!")).isAuthenticated());
    }
}
