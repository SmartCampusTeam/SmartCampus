package com.smartcampus.repository;

import com.smartcampus.entity.Reservation;
import com.smartcampus.entity.StatutReservation;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findAllByOrderByIdAsc();

    @EntityGraph(attributePaths = {"room"})
    List<Reservation> findAllByRequester_EmailOrderByCreatedAtDesc(String email);

    long countByStatus(StatutReservation status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from Reservation r where r.id = :id")
    Optional<Reservation> lockById(@Param("id") Long id);

    @Query("""
            select count(r)
            from Reservation r
            where r.room.id = :room
              and r.date = :day
              and r.status <> :cancelled
              and r.status <> :rejected
              and (:excludeId is null or r.id <> :excludeId)
              and r.startTime < :end
              and r.endTime > :start
            """)
    long countOverlappingReservations(
            @Param("room") Long room,
            @Param("day") LocalDate day,
            @Param("rejected") StatutReservation rejected,
            @Param("cancelled") StatutReservation cancelled,
            @Param("excludeId") Long excludeId,
            @Param("start") LocalTime start,
            @Param("end") LocalTime end);
}
