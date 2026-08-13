package com.bnlsoft.ocpp.rest.mog_database.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bnlsoft.ocpp.rest.mog_database.dto.TbCar;

public interface TbCarRepository extends JpaRepository<TbCar, Integer> {
    
Optional<TbCar> findByRfidIdx(Integer rfidIdx);

}
