package com.smartcampus.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

public class StudentReservationForm {

    @NotNull(message = "Choisissez une salle.")
    private Long salleId;

    @NotBlank(message = "Indiquez la raison de la réservation.")
    @Size(max = 1000, message = "La raison est trop longue.")
    private String raison;

    @NotNull(message = "Choisissez une date.")
    @FutureOrPresent(message = "La date doit être aujourd'hui ou dans le futur.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateReservation;

    @NotNull(message = "Indiquez l'heure de début.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    private LocalTime heureDebut;

    @NotNull(message = "Indiquez l'heure de fin.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    private LocalTime heureFin;

    @Min(value = 1, message = "Le nombre de participants doit être au moins 1.")
    private int nombreParticipants;

    public Long getSalleId() {
        return salleId;
    }

    public void setSalleId(Long salleId) {
        this.salleId = salleId;
    }

    public String getRaison() {
        return raison;
    }

    public void setRaison(String raison) {
        this.raison = raison;
    }

    public LocalDate getDateReservation() {
        return dateReservation;
    }

    public void setDateReservation(LocalDate dateReservation) {
        this.dateReservation = dateReservation;
    }

    public LocalTime getHeureDebut() {
        return heureDebut;
    }

    public void setHeureDebut(LocalTime heureDebut) {
        this.heureDebut = heureDebut;
    }

    public LocalTime getHeureFin() {
        return heureFin;
    }

    public void setHeureFin(LocalTime heureFin) {
        this.heureFin = heureFin;
    }

    public int getNombreParticipants() {
        return nombreParticipants;
    }

    public void setNombreParticipants(int nombreParticipants) {
        this.nombreParticipants = nombreParticipants;
    }
}
