package com.bnlsoft.ocpp.rest.mog_database.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bnlsoft.ocpp.rest.mog_database.dto.UnitPrice;

public interface UnitPriceRepository extends JpaRepository<UnitPrice, Integer> {
    
    <Optional>UnitPrice findById(int id);

}
