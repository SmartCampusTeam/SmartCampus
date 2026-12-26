package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "reservation", schema = "public")
@Getter @Setter @NoArgsConstructor
public class Reservation {

    public enum Type { COURS_RATTRAPAGE, REUNION, ACTIVITE_PARASCOLAIRE, FORMATION, SOUTENANCE_THESE }
    public enum Statut { EN_ATTENTE, VALIDEE, REFUSEE, ANNULEE }

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
private ReservationDetails details;

public void setDetails(ReservationDetails details) {
    this.details = details;
    if (details != null) {
        details.setReservation(this);
    }
}

    @ManyToOne(optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur demandeur;

    @ManyToOne(optional = false)
    @JoinColumn(name = "salle_id", nullable = false)
    private Salle salle;

    @Column(name = "date_reservation", nullable = false)
private LocalDate dateReservation;

@Column(name = "heure_debut", nullable = false)
private LocalTime heureDebut;

@Column(name = "heure_fin", nullable = false)
private LocalTime heureFin;

public LocalDateTime getDateDebut() {
    return dateReservation == null || heureDebut == null
            ? null : dateReservation.atTime(heureDebut);
}

public void setDateDebut(LocalDateTime value) {
    setDateReservation(value);
    this.heureDebut = value.toLocalTime();
}

public LocalDateTime getDateFin() {
    return dateReservation == null || heureFin == null
            ? null : dateReservation.atTime(heureFin);
}

public void setDateFin(LocalDateTime value) {
    setDateReservation(value);
    this.heureFin = value.toLocalTime();
}

private void setDateReservation(LocalDateTime value) {
    LocalDate date = value.toLocalDate();
    if (dateReservation != null && !dateReservation.equals(date)) {
        throw new IllegalArgumentException("La réservation doit tenir sur une seule journée");
    }
    this.dateReservation = date;
}

    /** Intitulé généré : « Rattrapage — DevOps (GI3) ». */
    @Column(name = "nombre_participants", nullable = false)
    private int nbParticipants;

   

    @Enumerated(EnumType.STRING)
    private Statut statut = Statut.EN_ATTENTE;

    
    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateDemande = LocalDateTime.now();

    /** Score de priorité (type + urgence) utilisé pour trier les demandes côté administration. */
    

    // --- Informations destinées à convaincre l'administration ---
    
    

@Column(name = "raison", nullable = false, length = 1000)
    private String justification;

    private ReservationDetails detailsOrCreate() {
    if (details == null) {
        details = new ReservationDetails();
        details.setReservation(this);
    }
    return details;
}

public String getObjet() {
    return details == null ? null : details.getObjet();
}

public void setObjet(String value) {
    detailsOrCreate().setObjet(value);
}

public Type getType() {
    return details == null ? null : details.getType();
}

public void setType(Type value) {
    detailsOrCreate().setType(value);
}

public String getMotifRefus() {
    return details == null ? null : details.getMotifRefus();
}

public void setMotifRefus(String value) {
    detailsOrCreate().setMotifRefus(value);
}

public int getPriorite() {
    return details == null ? 0 : details.getPriorite();
}

public void setPriorite(int value) {
    detailsOrCreate().setPriorite(value);
}

public String getMatiere() {
    return details == null ? null : details.getMatiere();
}

public void setMatiere(String value) {
    detailsOrCreate().setMatiere(value);
}

public String getNiveau() {
    return details == null ? null : details.getNiveau();
}

public void setNiveau(String value) {
    detailsOrCreate().setNiveau(value);
}

public boolean isUrgent() {
    return details != null && details.isUrgent();
}

public void setUrgent(boolean value) {
    detailsOrCreate().setUrgent(value);
}

public boolean isNotifierEtudiants() {
    return details != null && details.isNotifierEtudiants();
}

public void setNotifierEtudiants(boolean value) {
    detailsOrCreate().setNotifierEtudiants(value);
}

   

    
}