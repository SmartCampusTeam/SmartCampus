package com.example.demo.service;

import com.example.demo.dto.Dtos.SalleView;
import com.example.demo.entity.Batiment;
import com.example.demo.entity.Reservation;
import com.example.demo.entity.Reservation.Statut;
import com.example.demo.entity.Salle;
import com.example.demo.entity.SalleDetails;
import com.example.demo.entity.Seance;
import com.example.demo.repository.ReservationRepository;
import com.example.demo.repository.SalleDetailsRepository;
import com.example.demo.repository.SalleRepository;
import com.example.demo.repository.SeanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class SalleService {

    private final SalleRepository salles;
    private final SalleDetailsRepository salleDetails;
    private final SeanceRepository seances;
    private final ReservationRepository reservations;

    @Transactional(readOnly = true)
    public List<SalleView> disponibilites(LocalDateTime debut, LocalDateTime fin) {
        if (!fin.isAfter(debut) || !debut.toLocalDate().equals(fin.toLocalDate())) {
            throw new IllegalArgumentException("Créneau invalide : même jour, fin après début");
        }

        List<Salle> sallesActives = salles.findByActiveTrueOrderByNomAsc();
        if (sallesActives.isEmpty()) {
            return List.of();
        }

        List<Long> salleIds = sallesActives.stream().map(Salle::getId).toList();
        Map<Long, SalleDetails> detailsParSalle = new HashMap<>();
        salleDetails.findAllBySalleIdIn(salleIds)
                .forEach(details -> detailsParSalle.put(details.getSalleId(), details));

        List<Reservation> resas = reservations.findOverlapping(
        List.of(Statut.VALIDEE, Statut.EN_ATTENTE),
        debut.toLocalDate(),
        fin.toLocalTime(),
        debut.toLocalTime());
        List<Seance> cours = seances.findByJour(debut.getDayOfWeek()).stream()
                .filter(s -> s.getHeureDebut().isBefore(fin.toLocalTime())
                        && s.getHeureFin().isAfter(debut.toLocalTime()))
                .toList();

        return sallesActives.stream().map(salle -> {
            SalleDetails details = detailsParSalle.get(salle.getId());
            Batiment batiment = details == null ? null : details.getBatiment();
            boolean localisationComplete = localisationComplete(details, batiment);

            String batimentNom = batiment != null
                    ? batiment.getNom()
                    : salle.getBatiment();
            if (batimentNom == null || batimentNom.isBlank()) {
                batimentNom = "Bâtiment à confirmer";
            }

            String etat = "LIBRE";
            String detailEtat = "Disponible sur ce créneau";
            var cour = cours.stream()
                    .filter(c -> c.getSalle().getId().equals(salle.getId()))
                    .findFirst();
            var confirmee = resas.stream()
                    .filter(r -> r.getSalle().getId().equals(salle.getId())
                            && r.getStatut() == Statut.VALIDEE)
                    .findFirst();
            long attente = resas.stream()
                    .filter(r -> r.getSalle().getId().equals(salle.getId())
                            && r.getStatut() == Statut.EN_ATTENTE)
                    .count();

            if (cour.isPresent()) {
                etat = "OCCUPEE";
                detailEtat = "Cours : " + cour.get().getMatiere()
                        + " (" + cour.get().getGroupe() + ")";
            } else if (confirmee.isPresent()) {
                etat = "OCCUPEE";
                detailEtat = "Réservée : " + confirmee.get().getObjet();
            } else if (attente > 0) {
                etat = "EN_ATTENTE";
                detailEtat = attente + " demande(s) en attente sur ce créneau";
            }

            Salle.TypeSalle type = details == null ? null : details.getType();

            return new SalleView(
                    salle.getId(),
                    salle.getNom(),
                    localisationComplete ? batiment.getId() : null,
                    batimentNom,
                    details == null ? null : details.getEtage(),
                    type == null ? null : type.name(),
                    salle.getCapacite(),
                    details == null ? null : details.getEquipements(),
                    details == null ? null : details.getColonne(),
                    details == null ? null : details.getLigne(),
                    details == null ? null : details.getLargeur(),
                    details == null ? null : details.getHauteur(),
                    etat,
                    detailEtat
            );
        }).toList();
    }

    private static boolean localisationComplete(SalleDetails details, Batiment batiment) {
        if (details == null || batiment == null
                || details.getEtage() == null
                || details.getColonne() == null
                || details.getLigne() == null
                || details.getLargeur() == null
                || details.getHauteur() == null
                || details.getLargeur() <= 0
                || details.getHauteur() <= 0
                || batiment.getGridCols() <= 0
                || batiment.getGridRows() <= 0
                || batiment.getPolygone() == null
                || batiment.getPolygone().isBlank()) {
            return false;
        }

        return details.getColonne() >= 0
                && details.getLigne() >= 0
                && details.getColonne() + details.getLargeur() <= batiment.getGridCols()
                && details.getLigne() + details.getHauteur() <= batiment.getGridRows();
    }
}