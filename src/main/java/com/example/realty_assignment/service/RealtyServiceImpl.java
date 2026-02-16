package com.example.realty_assignment.service;

import com.example.realty_assignment.entity.Realty;
import com.example.realty_assignment.repository.RealtyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class RealtyServiceImpl implements RealtyService {

    @Autowired
    private RealtyRepository realtyRepository;

    @Override
    public List<Realty> getAllRealties() {
        return realtyRepository.findAll();
    }

    @Override
    public Realty getRealtyById(Long id) {
        return realtyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Realty not found with id: " + id));
    }

    @Override
    public Realty saveRealty(Realty realty) {
        // ✅ Corrected getters
        if (realty.getArea() <= 0 || realty.getPriceUsd() <= 0) {
            throw new IllegalArgumentException("Area and Price must be greater than 0");
        }
        return realtyRepository.save(realty);
    }

    @Override
    public void deleteRealty(Long id) {
        realtyRepository.deleteById(id);
    }
}

