package com.bnlsoft.ocpp.rest.mog_database.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bnlsoft.ocpp.rest.mog_database.dto.TbUnitPrice;

public interface TbUnitPriceRepository extends JpaRepository<TbUnitPrice, Integer> {
    
Optional<TbUnitPrice> findBySid(String sid);

}
