package com.ecole.reservation.repository;

import com.ecole.reservation.domain.Salle;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SalleRepository extends JpaRepository<Salle, Long> {
}