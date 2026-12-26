package com.example.demo.repository;

import com.example.demo.entity.SalleDetails;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface SalleDetailsRepository
        extends JpaRepository<SalleDetails, Long> {

    List<SalleDetails> findAllBySalleIdIn(Collection<Long> salleIds);
}