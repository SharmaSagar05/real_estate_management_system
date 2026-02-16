package com.example.realty_assignment.repository;

import com.example.realty_assignment.entity.Realty;
import com.example.realty_assignment.entity.RealtyRequest;
import com.example.realty_assignment.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RealtyRequestRepository extends JpaRepository<RealtyRequest, Long> {
    
    // Find all requests by buyer
    List<RealtyRequest> findByBuyer(User buyer);
    
    // Find all requests by buyer ordered by date
    List<RealtyRequest> findByBuyerOrderByRequestDateDesc(User buyer);
    
    // Find all requests for properties owned by a seller
    List<RealtyRequest> findByRealty_SellerOrderByRequestDateDesc(User seller);
    
    // Find all requests ordered by date (for admin)
    List<RealtyRequest> findAllByOrderByRequestDateDesc();
    
    // Find all requests for a specific property
    List<RealtyRequest> findByRealty(Realty realty);
}
