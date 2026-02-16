package com.example.realty_assignment.repository;

import com.example.realty_assignment.entity.RealtyType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RealtyTypeRepository extends JpaRepository<RealtyType, Long> {
}
