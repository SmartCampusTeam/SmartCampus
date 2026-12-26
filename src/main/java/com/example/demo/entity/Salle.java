package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "salle")
@Getter
@Setter
@NoArgsConstructor
public class Salle {

    public enum TypeSalle {
        AMPHI, SALLE_COURS, LABO, SOUTENANCE, REUNION
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nom", nullable = false)
    private String nom;

    @Column(name = "batiment")
    private String batiment;

    @Column(name = "capacite", nullable = false)
    private int capacite;

    @Column(name = "active", nullable = false)
    private boolean active = true;
}