package com.example.realty_assignment.service;

import com.example.realty_assignment.entity.Realty;
import java.util.List;

public interface RealtyService {

    List<Realty> getAllRealties();

    Realty getRealtyById(Long id);

    Realty saveRealty(Realty realty);

    void deleteRealty(Long id);
}

