package com.example.demo.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "professeur_salle_details")
@Getter
@Setter
@NoArgsConstructor
public class SalleDetails {

    @Id
    @Column(name = "salle_id")
    private Long salleId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @MapsId
    @JoinColumn(name = "salle_id")
    private Salle salle;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "batiment_id")
    private Batiment batiment;

    @Column(name = "etage")
    private Integer etage;

    @Enumerated(EnumType.STRING)
    @Column(name = "type")
    private Salle.TypeSalle type;

    @Column(name = "equipements", columnDefinition = "text")
    private String equipements;

    @Column(name = "colonne")
    private Integer colonne;

    @Column(name = "ligne")
    private Integer ligne;

    @Column(name = "largeur")
    private Integer largeur;

    @Column(name = "hauteur")
    private Integer hauteur;
}