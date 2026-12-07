package com.ecole.reservation.service;

import com.ecole.reservation.domain.Reservation;
import com.ecole.reservation.domain.Salle;
import com.ecole.reservation.domain.StatutReservation;
import com.ecole.reservation.domain.Utilisateur;
import com.ecole.reservation.dto.ReservationForm;
import com.ecole.reservation.repository.ReservationRepository;
import com.ecole.reservation.repository.SalleRepository;
import com.ecole.reservation.repository.UtilisateurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Profile("!k8s-demo")
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final SalleRepository salleRepository;
    private final UtilisateurRepository utilisateurRepository;

    @Transactional(readOnly = true)
    public List<Reservation> listerPourUtilisateur(String email) {
        return reservationRepository.findByUtilisateurEmailOrderByDateCreationDesc(email);
    }

    @Transactional
    public Reservation creer(String email, ReservationForm form) {

        Utilisateur utilisateur = utilisateurRepository.findByEmailIgnoreCase(email.trim())
                .filter(user -> "ETUDIANT".equals(user.getRole())
                        || "ETUDIANT_RESPONSABLE".equals(user.getRole()))
                .filter(Utilisateur::isActive)
                .orElseThrow(() -> new IllegalArgumentException("Étudiant introuvable ou inactif."));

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
        reservation.setUtilisateur(utilisateur);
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