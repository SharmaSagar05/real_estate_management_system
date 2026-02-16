package com.example.realty_assignment.service;

import com.example.realty_assignment.entity.Realty;
import com.example.realty_assignment.entity.RealtyRequest;
import com.example.realty_assignment.repository.RealtyRequestRepository;
import com.example.realty_assignment.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class RealtyRequestService {

    private final RealtyRequestRepository requestRepository;

    public RealtyRequestService(RealtyRequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    @Transactional
    public RealtyRequest createRequest(Realty realty, User buyer, String requestType, String comments) {
        RealtyRequest request = new RealtyRequest(realty, buyer, requestType, comments);
        return requestRepository.save(request);
    }

    @Transactional
    public void approveRequest(Long requestId) {
        Optional<RealtyRequest> request = requestRepository.findById(requestId);
        request.ifPresent(r -> {
            r.setStatus(RealtyRequest.RequestStatus.APPROVED);
            requestRepository.save(r);
        });
    }

    @Transactional
    public void rejectRequest(Long requestId) {
        Optional<RealtyRequest> request = requestRepository.findById(requestId);
        request.ifPresent(r -> {
            r.setStatus(RealtyRequest.RequestStatus.REJECTED);
            requestRepository.save(r);
        });
    }

    public List<RealtyRequest> getRequestsByBuyer(User buyer) {
        return requestRepository.findByBuyerOrderByRequestDateDesc(buyer);
    }

    public List<RealtyRequest> getRequestsBySeller(User seller) {
        return requestRepository.findByRealty_SellerOrderByRequestDateDesc(seller);
    }

    public List<RealtyRequest> getAllRequests() {
        return requestRepository.findAllByOrderByRequestDateDesc();
    }

    public Optional<RealtyRequest> getRequestById(Long id) {
        return requestRepository.findById(id);
    }
}
