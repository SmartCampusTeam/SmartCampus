package com.smartcampus.service;

import com.smartcampus.dto.StudentReservationForm;
import com.smartcampus.entity.AppUser;
import com.smartcampus.entity.Reservation;
import com.smartcampus.entity.Role;
import com.smartcampus.entity.Room;
import com.smartcampus.entity.StatutReservation;
import com.smartcampus.repository.ReservationRepository;
import com.smartcampus.repository.RoomRepository;
import com.smartcampus.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;

@Service
public class StudentReservationService {

    private static final ZoneId CAMPUS_ZONE = ZoneId.of("Africa/Casablanca");

    private final UserRepository users;
    private final RoomRepository rooms;
    private final ReservationRepository reservations;

    public StudentReservationService(
            UserRepository users,
            RoomRepository rooms,
            ReservationRepository reservations) {
        this.users = users;
        this.rooms = rooms;
        this.reservations = reservations;
    }

    @Transactional(readOnly = true)
    public AppUser getStudent(String email) {
        return users.findByEmailIgnoreCase(email)
                .filter(AppUser::isActive)
                .filter(user -> user.getRole() == Role.ETUDIANT
                        || user.getRole() == Role.ETUDIANT_RESPONSABLE)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Étudiant connecté introuvable."));
    }

    @Transactional(readOnly = true)
    public List<Reservation> listForStudent(String email) {
        getStudent(email);
        return reservations.findAllByRequester_EmailOrderByCreatedAtDesc(email);
    }

    @Transactional
    public Reservation create(String email, StudentReservationForm form) {
        AppUser student = getStudent(email);
        Room room = rooms.lockById(form.getSalleId())
                .orElseThrow(() -> new IllegalArgumentException("Salle introuvable."));

        if (!room.isActive()) {
            throw new IllegalArgumentException("Cette salle n'est pas disponible.");
        }
        if (!form.getHeureFin().isAfter(form.getHeureDebut())) {
            throw new IllegalArgumentException(
                    "L'heure de fin doit être après l'heure de début.");
        }
        if (form.getNombreParticipants() > room.getCapacity()) {
            throw new IllegalArgumentException(
                    "La salle " + room.getName() + " ne peut accueillir que "
                            + room.getCapacity() + " personnes.");
        }

        if (reservations.countOverlappingReservations(
                room.getId(),
                form.getDateReservation(),
                StatutReservation.REFUSEE,
                StatutReservation.ANNULEE,
                null,
                form.getHeureDebut(),
                form.getHeureFin()) > 0) {
            throw new IllegalArgumentException(
                    "Cette salle est déjà réservée sur ce créneau.");
        }

        if (LocalDateTime.of(form.getDateReservation(), form.getHeureDebut())
                .isBefore(LocalDateTime.now(CAMPUS_ZONE))) {
            throw new IllegalArgumentException("Le créneau doit être futur.");
        }

        Reservation reservation = new Reservation(
                student,
                room,
                form.getDateReservation(),
                form.getHeureDebut(),
                form.getHeureFin(),
                form.getNombreParticipants(),
                form.getRaison().trim(),
                StatutReservation.EN_ATTENTE);
        return reservations.save(reservation);
    }
}
