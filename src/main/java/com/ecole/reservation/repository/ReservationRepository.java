package com.ecole.reservation.repository;

import com.ecole.reservation.domain.Reservation;
import com.ecole.reservation.domain.StatutReservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByUtilisateurEmailOrderByDateCreationDesc(String email);

    boolean existsBySalleIdAndDateReservationAndStatutNotAndHeureDebutLessThanAndHeureFinGreaterThan(
            Long salleId,
            LocalDate dateReservation,
            StatutReservation statut,
            LocalTime heureFin,
            LocalTime heureDebut
    );
}