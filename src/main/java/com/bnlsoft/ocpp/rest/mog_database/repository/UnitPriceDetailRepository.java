package com.bnlsoft.ocpp.rest.mog_database.repository;

import java.util.List;
import java.util.Optional;

import com.bnlsoft.ocpp.rest.mog_database.dto.UnitPriceDetailId;
import org.springframework.data.jpa.repository.JpaRepository;

import com.bnlsoft.ocpp.rest.mog_database.dto.UnitPriceDetail;

public interface UnitPriceDetailRepository extends JpaRepository<UnitPriceDetail, UnitPriceDetailId> {
    
    //List<UnitPriceDetail> findByuidAndHour(int uid, int hour);
    Optional<UnitPriceDetail> findById_UidAndId_DivideAndId_Hour(int uid, int divide, int hour);
}
