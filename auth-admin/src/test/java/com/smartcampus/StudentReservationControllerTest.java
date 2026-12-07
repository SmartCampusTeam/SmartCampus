package com.smartcampus;

import com.smartcampus.entity.AppUser;
import com.smartcampus.entity.Reservation;
import com.smartcampus.entity.Role;
import com.smartcampus.entity.Room;
import com.smartcampus.entity.StatutReservation;
import com.smartcampus.repository.ReservationRepository;
import com.smartcampus.repository.RoomRepository;
import com.smartcampus.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class StudentReservationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository users;

    @Autowired
    private RoomRepository rooms;

    @Autowired
    private ReservationRepository reservations;

    @Test
    @WithMockUser(username = "student@smartcampus.local", roles = "ETUDIANT_RESPONSABLE")
    void rendersStudentDashboardWithSharedReservationData() throws Exception {
        AppUser student = users.saveAndFlush(new AppUser(
                "Etudiant Test",
                "student@smartcampus.local",
                "{noop}test-password",
                Role.ETUDIANT_RESPONSABLE));
        Room room = rooms.saveAndFlush(new Room("Salle A101", "A", 30));
        reservations.save(new Reservation(
                student,
                room,
                LocalDate.now().plusDays(1),
                LocalTime.of(9, 0),
                LocalTime.of(10, 0),
                12,
                "Réunion du club",
                StatutReservation.EN_ATTENTE));

        mockMvc.perform(get("/etudiant/dashboard"))
                .andExpect(status().isOk())
                .andExpect(view().name("etudiant/dashboard"))
                .andExpect(content().string(containsString("Etudiant Test")))
                .andExpect(content().string(containsString("Salle A101")))
                .andExpect(content().string(containsString("Réunion du club")))
                .andExpect(content().string(containsString("EN_ATTENTE")));

        mockMvc.perform(get("/etudiant/reservations/nouvelle"))
                .andExpect(status().isOk())
                .andExpect(view().name("etudiant/reservation-form"))
                .andExpect(content().string(containsString("Salle A101")));
    }
}
