package com.smartcampus.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;

@Entity
@Table(name = "reservation")
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private AppUser requester;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "salle_id", nullable = false)
    private Room room;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "date_reservation", nullable = false)
    private LocalDate date;

    @Column(name = "heure_debut", nullable = false)
    private LocalTime startTime;

    @Column(name = "heure_fin", nullable = false)
    private LocalTime endTime;

    @Column(name = "nombre_participants", nullable = false)
    private int participants;

    @Column(name = "raison", nullable = false, length = 1000)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false)
    private StatutReservation status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "traite_par")
    private AppUser processedBy;

    protected Reservation() {
    }

    public Reservation(
            AppUser requester,
            Room room,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            int participants,
            String reason,
            StatutReservation status) {
        this.requester = requester;
        this.room = room;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.participants = participants;
        this.reason = reason;
        this.status = status;
        this.createdAt = LocalDateTime.now(ZoneId.of("Africa/Casablanca"));
    }

    public Long getId() {
        return id;
    }

    public AppUser getRequester() {
        return requester;
    }

    public Room getRoom() {
        return room;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public int getParticipants() {
        return participants;
    }

    public String getReason() {
        return reason;
    }

    public StatutReservation getStatus() {
        return status;
    }

    public void decide(StatutReservation status, AppUser admin) {
        this.status = status;
        this.processedBy = admin;
    }
}
