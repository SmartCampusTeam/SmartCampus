package com.smartcampus.repository;
import com.smartcampus.entity.Reservation;
import com.smartcampus.dto.ReservationDtos.Status;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.*;
import java.util.*;
public interface ReservationRepository extends JpaRepository<Reservation,Long> {
 List<Reservation> findAllByOrderByIdAsc();
 long countByStatus(Status status);
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select r from Reservation r where r.id=:id")
 Optional<Reservation> lockById(@Param("id") Long id);
 @Query("select count(r) from Reservation r where r.room.id=:room and r.date=:day and r.status=:status and r.startTime < :end and r.endTime > :start")
 long overlaps(@Param("room") Long room,@Param("day") LocalDate day,@Param("status") Status status,@Param("start") LocalTime start,@Param("end") LocalTime end);
}
