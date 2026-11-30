package com.ecole.reservation.dto;

import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalTime;

@Getter
@Setter
public class ReservationForm {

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
}