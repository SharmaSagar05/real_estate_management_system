package com.example.realty_assignment.repository;

import com.example.realty_assignment.entity.RealtyVisit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RealtyVisitRepository extends JpaRepository<RealtyVisit, Long> {
    List<RealtyVisit> findByRealtyId(Long realtyId);
}
