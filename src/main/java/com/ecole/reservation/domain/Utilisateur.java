package com.ecole.reservation.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "utilisateur", schema = "public")
@Getter
@NoArgsConstructor
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    private String prenom;

    @Column(nullable = false)
    private String email;

    @Column(name = "mot_de_passe", nullable = false)
    private String passwordHash;

    @Column(nullable = false)
    private String role;

    @Column(name = "actif", nullable = false)
    private boolean active;

    private String departement;

    private String grade;

    private String telephone;

    private String bureau;

    @Column(length = 600)
    private String bio;

    @Column(columnDefinition = "TEXT")
    private String photo;

    private String groupe;

    @Column(name = "notif_auto", nullable = false)
    private boolean notifAuto;

    public Utilisateur(Long id, String email, String passwordHash,
                       String role, boolean active) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.active = active;
    }

    public String getFullName() {
        return ((prenom == null ? "" : prenom)
                + " "
                + (nom == null ? "" : nom)).trim();
    }
}
