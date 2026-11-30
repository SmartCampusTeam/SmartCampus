package com.ecole.reservation.service;

import com.ecole.reservation.domain.Etudiant;
import com.ecole.reservation.domain.Reservation;
import com.ecole.reservation.domain.Salle;
import com.ecole.reservation.domain.StatutReservation;
import com.ecole.reservation.dto.ReservationForm;
import com.ecole.reservation.repository.EtudiantRepository;
import com.ecole.reservation.repository.ReservationRepository;
import com.ecole.reservation.repository.SalleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final SalleRepository salleRepository;
    private final EtudiantRepository etudiantRepository;

    @Transactional(readOnly = true)
    public List<Reservation> listerPourEtudiant(String email) {
        return reservationRepository.findByEtudiantEmailOrderByDateCreationDesc(email);
    }

    @Transactional
    public Reservation creer(String email, ReservationForm form) {

        Etudiant etudiant = etudiantRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Étudiant introuvable."));

        Salle salle = salleRepository.findById(form.getSalleId())
                .orElseThrow(() -> new IllegalArgumentException("Salle introuvable."));

        if (!form.getHeureFin().isAfter(form.getHeureDebut())) {
            throw new IllegalArgumentException("L'heure de fin doit être après l'heure de début.");
        }

        if (form.getNombreParticipants() > salle.getCapacite()) {
            throw new IllegalArgumentException(
                    "La salle " + salle.getNom() + " ne peut accueillir que "
                            + salle.getCapacite() + " personnes."
            );
        }

        boolean conflit = reservationRepository
                .existsBySalleIdAndDateReservationAndStatutNotAndHeureDebutLessThanAndHeureFinGreaterThan(
                        salle.getId(),
                        form.getDateReservation(),
                        StatutReservation.REFUSEE,
                        form.getHeureFin(),
                        form.getHeureDebut()
                );

        if (conflit) {
            throw new IllegalArgumentException("Cette salle est déjà réservée sur ce créneau.");
        }

        Reservation reservation = new Reservation();
        reservation.setEtudiant(etudiant);
        reservation.setSalle(salle);
        reservation.setRaison(form.getRaison());
        reservation.setDateReservation(form.getDateReservation());
        reservation.setHeureDebut(form.getHeureDebut());
        reservation.setHeureFin(form.getHeureFin());
        reservation.setNombreParticipants(form.getNombreParticipants());
        reservation.setStatut(StatutReservation.EN_ATTENTE);
        reservation.setDateCreation(LocalDateTime.now());

        return reservationRepository.save(reservation);
    }
}