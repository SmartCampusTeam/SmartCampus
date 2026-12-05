package com.smartcampus.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "utilisateur")
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;
    private String prenom;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "mot_de_passe", nullable = false)
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(name = "actif", nullable = false)
    private boolean active = true;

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
    private boolean notifAuto = true;

    public AppUser() {}

    public AppUser(String fullName, String email,
                   String passwordHash, Role role) {
        this.nom = fullName;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public Long getId() { return id; }

    public String getFullName() {
        return ((prenom == null ? "" : prenom)
                + " " +
                (nom == null ? "" : nom)).trim();
    }

    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public boolean isActive() { return active; }

    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public String getDepartement() { return departement; }
    public String getGrade() { return grade; }
    public String getTelephone() { return telephone; }
    public String getBureau() { return bureau; }
    public String getBio() { return bio; }
    public String getPhoto() { return photo; }
    public String getGroupe() { return groupe; }
    public boolean isNotifAuto() { return notifAuto; }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void setNom(String nom) { this.nom = nom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public void setDepartement(String v) { this.departement = v; }
    public void setGrade(String v) { this.grade = v; }
    public void setTelephone(String v) { this.telephone = v; }
    public void setBureau(String v) { this.bureau = v; }
    public void setBio(String v) { this.bio = v; }
    public void setPhoto(String v) { this.photo = v; }
    public void setGroupe(String v) { this.groupe = v; }
    public void setNotifAuto(boolean v) { this.notifAuto = v; }
}
