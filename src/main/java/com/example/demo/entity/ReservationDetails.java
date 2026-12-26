package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "professeur_reservation_details", schema = "public")
@Getter
@Setter
@NoArgsConstructor
public class ReservationDetails {

    @Id
    @Column(name = "reservation_id")
    private Long reservationId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "reservation_id", nullable = false)
    private Reservation reservation;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 40)
    private Reservation.Type type;

    @Column(name = "matiere", nullable = false, length = 120)
    private String matiere;

    @Column(name = "niveau", nullable = false, length = 80)
    private String niveau;

    @Column(name = "objet", nullable = false, length = 255)
    private String objet;

    @Column(name = "motif_refus", length = 1000)
    private String motifRefus;

    @Column(name = "priorite", nullable = false)
    private int priorite = 1;

    @Column(name = "urgent", nullable = false)
    private boolean urgent;

    @Column(name = "notifier_etudiants", nullable = false)
    private boolean notifierEtudiants;
}