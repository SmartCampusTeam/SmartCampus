package com.example.demo.repository;

import com.example.demo.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByDemandeurIdOrderByDateDemandeDesc(Long demandeurId);

    @Query("""
            select r
            from Reservation r
            left join r.details d
            where r.statut = :statut
            order by coalesce(d.priorite, 0) desc, r.dateDemande asc
            """)
    List<Reservation> findByStatutOrderByPrioriteDescDateDemandeAsc(
            @Param("statut") Reservation.Statut statut);

    @Query("""
            select r
            from Reservation r
            where r.statut in :statuts
              and r.dateReservation = :jour
              and r.heureDebut < :fin
              and r.heureFin > :debut
            """)
    List<Reservation> findOverlapping(
            @Param("statuts") Collection<Reservation.Statut> statuts,
            @Param("jour") LocalDate jour,
            @Param("fin") LocalTime fin,
            @Param("debut") LocalTime debut);
}