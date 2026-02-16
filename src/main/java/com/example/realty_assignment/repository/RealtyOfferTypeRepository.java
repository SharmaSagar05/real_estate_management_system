package com.example.realty_assignment.repository;

import com.example.realty_assignment.entity.RealtyOfferType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RealtyOfferTypeRepository extends JpaRepository<RealtyOfferType, Long> {
}
