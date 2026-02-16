package com.example.realty_assignment.repository;

import com.example.realty_assignment.entity.Realty;
import com.example.realty_assignment.entity.RealtyType;
import com.example.realty_assignment.entity.RealtyOfferType;
import com.example.realty_assignment.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
 
@Repository
public interface RealtyRepository extends JpaRepository<Realty, Long> {
    List<Realty> findByRealtyTypeAndRealtyOfferType(RealtyType realtyType, RealtyOfferType realtyOfferType);
    List<Realty> findBySeller(User seller);
}
