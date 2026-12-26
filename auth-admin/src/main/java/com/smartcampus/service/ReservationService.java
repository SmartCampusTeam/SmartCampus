package com.smartcampus.service;

import com.smartcampus.dto.ReservationDtos.*;
import com.smartcampus.entity.*;
import com.smartcampus.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReservationService {

    private static final ZoneId CAMPUS_ZONE = ZoneId.of("Africa/Casablanca");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

    private final UserRepository users;
    private final RoomRepository rooms;
    private final ReservationRepository reservations;

    public ReservationService(
            UserRepository users,
            RoomRepository rooms,
            ReservationRepository reservations) {
        this.users = users;
        this.rooms = rooms;
        this.reservations = reservations;
    }

    private AppUser admin(String email) {
        return users.findByEmailIgnoreCase(email)
                .filter(AppUser::isActive)
                .filter(user -> user.getRole() == Role.ADMIN)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "Administrateur requis"));
    }

    private Room room(Long id) {
        return rooms.lockById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Salle introuvable"));
    }

    private void availability(
            Room room,
            LocalDate day,
            LocalTime start,
            LocalTime end,
            int participants,
            Long excludedReservationId) {
        if (!room.isActive()
                || participants < 1
                || participants > room.getCapacity()
                || !start.isBefore(end)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Salle, capacité ou créneau invalide");
        }

        if (reservations.countOverlappingReservations(
                room.getId(),
                day,
                StatutReservation.REFUSEE,
                StatutReservation.ANNULEE,
                excludedReservationId,
                start,
                end) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Salle déjà réservée sur ce créneau");
        }
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> listRooms() {
        return rooms.findByActiveTrueOrderByNameAsc().stream()
                .map(room -> new RoomResponse(
                        room.getId(),
                        room.getName(),
                        room.getBuilding(),
                        room.getCapacity()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReservationResponse> getAllReservations() {
        return reservations.findAllByOrderByIdAsc().stream()
                .map(this::response)
                .toList();
    }

    @Transactional
    public ReservationResponse create(String email, CreateReservationRequest request) {
        AppUser user = admin(email);
        Room room = room(request.roomId());
        LocalDateTime start = LocalDateTime.of(request.date(), request.startTime());
        if (start.isBefore(LocalDateTime.now(CAMPUS_ZONE))) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Le créneau doit être futur");
        }

        availability(
                room,
                request.date(),
                request.startTime(),
                request.endTime(),
                request.participants(),
                null);

        Reservation reservation = new Reservation(
                user,
                room,
                request.date(),
                request.startTime(),
                request.endTime(),
                request.participants(),
                request.reason().trim(),
                StatutReservation.EN_ATTENTE);
        return response(reservations.save(reservation));
    }

    @Transactional
    public ReservationResponse decide(Long id, Status status, String email) {
        AppUser admin = admin(email);
        Reservation reservation = reservations.lockById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Réservation introuvable"));
        if (reservation.getStatus() != StatutReservation.EN_ATTENTE) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Demande déjà traitée");
        }

        StatutReservation newStatus = toDomainStatus(status);
        if (newStatus == StatutReservation.VALIDEE) {
            Room room = room(reservation.getRoom().getId());
            availability(
                    room,
                    reservation.getDate(),
                    reservation.getStartTime(),
                    reservation.getEndTime(),
                    reservation.getParticipants(),
                    reservation.getId());
        }

        reservation.decide(newStatus, admin);
        return response(reservation);
    }

    @Transactional(readOnly = true)
    public DashboardResponse dashboard() {
        return new DashboardResponse(
                users.count(),
                reservations.count(),
                reservations.countByStatus(StatutReservation.EN_ATTENTE),
                reservations.countByStatus(StatutReservation.VALIDEE),
                reservations.countByStatus(StatutReservation.REFUSEE),
                reservations.countByStatus(StatutReservation.ANNULEE)
            );
    }

    private ReservationResponse response(Reservation reservation) {
        return new ReservationResponse(
                reservation.getId(),
                reservation.getRequester().getFullName(),
                reservation.getRoom().getName(),
                reservation.getDate().toString(),
                reservation.getStartTime().format(TIME_FORMAT),
                reservation.getEndTime().format(TIME_FORMAT),
                toApiStatus(reservation.getStatus()),
                reservation.getParticipants(),
                reservation.getReason());
    }

    private static Status toApiStatus(StatutReservation status) {
        return switch (status) {
            case EN_ATTENTE -> Status.PENDING;
            case VALIDEE -> Status.APPROVED;
            case REFUSEE -> Status.REJECTED;
            case ANNULEE -> Status.CANCELLED;
        };
    }

    private static StatutReservation toDomainStatus(Status status) {
        return switch (status) {
            case PENDING -> StatutReservation.EN_ATTENTE;
            case APPROVED -> StatutReservation.VALIDEE;
            case REJECTED -> StatutReservation.REFUSEE;
            case CANCELLED -> StatutReservation.ANNULEE;
            
        };
    }
}
