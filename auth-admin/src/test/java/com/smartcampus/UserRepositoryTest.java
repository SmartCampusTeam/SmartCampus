package com.smartcampus;

import com.smartcampus.entity.AppUser;
import com.smartcampus.entity.Role;
import com.smartcampus.repository.UserRepository;
import com.smartcampus.service.ReservationService;
import com.smartcampus.repository.RoomRepository;
import com.smartcampus.entity.Room;
import com.smartcampus.dto.ReservationDtos.CreateReservationRequest;
import java.time.*;
import com.smartcampus.dto.ReservationDtos.Status;
import jakarta.persistence.EntityManager;
import org.springframework.web.server.ResponseStatusException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EntityManager entityManager;
    @Autowired private ReservationService service;
    @Autowired private RoomRepository rooms;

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
        var second=service.create(email,request);
        assertEquals(Status.PENDING,first.status());
        assertEquals(Status.APPROVED,service.decide(first.id(),Status.APPROVED,email).status());
        assertEquals(Status.REJECTED,service.decide(second.id(),Status.REJECTED,email).status());
        assertEquals(409,assertThrows(ResponseStatusException.class,()->service.create(email,request)).getStatusCode().value());
    }
}
