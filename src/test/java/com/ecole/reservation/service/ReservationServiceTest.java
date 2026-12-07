package com.ecole.reservation.service;

import com.ecole.reservation.domain.Reservation;
import com.ecole.reservation.domain.Salle;
import com.ecole.reservation.domain.Utilisateur;
import com.ecole.reservation.dto.ReservationForm;
import com.ecole.reservation.repository.ReservationRepository;
import com.ecole.reservation.repository.SalleRepository;
import com.ecole.reservation.repository.UtilisateurRepository;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReservationServiceTest {

    @Test
    void createsReservationLinkedToSharedUtilisateur() {
        ReservationRepository reservations = mock(ReservationRepository.class);
        SalleRepository salles = mock(SalleRepository.class);
        UtilisateurRepository utilisateurs = mock(UtilisateurRepository.class);

        Utilisateur amine = new Utilisateur(
                20L,
                "amine@ecole.ma",
                "{bcrypt}encoded",
                "ETUDIANT_RESPONSABLE",
                true
        );
        Salle salle = new Salle();
        salle.setId(3L);
        salle.setNom("Amphi C");
        salle.setCapacite(120);

        when(utilisateurs.findByEmailIgnoreCase("amine@ecole.ma"))
                .thenReturn(Optional.of(amine));
        when(salles.findById(3L)).thenReturn(Optional.of(salle));
        when(reservations.existsBySalleIdAndDateReservationAndStatutNotAndHeureDebutLessThanAndHeureFinGreaterThan(
                any(), any(), any(), any(), any()))
                .thenReturn(false);
        when(reservations.save(any(Reservation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ReservationForm form = new ReservationForm();
        form.setSalleId(3L);
        form.setRaison("Réunion du club");
        form.setDateReservation(LocalDate.now().plusDays(1));
        form.setHeureDebut(LocalTime.of(10, 0));
        form.setHeureFin(LocalTime.of(11, 0));
        form.setNombreParticipants(15);

        Reservation created = new ReservationService(
                reservations,
                salles,
                utilisateurs
        ).creer("amine@ecole.ma", form);

        assertThat(created.getUtilisateur().getId()).isEqualTo(20L);
        assertThat(created.getUtilisateur().getEmail()).isEqualTo("amine@ecole.ma");
    }
}
