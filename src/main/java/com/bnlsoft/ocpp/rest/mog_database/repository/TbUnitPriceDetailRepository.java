package com.bnlsoft.ocpp.rest.mog_database.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bnlsoft.ocpp.rest.mog_database.dto.TbUnitPriceDetail;

public interface TbUnitPriceDetailRepository extends JpaRepository<TbUnitPriceDetail, Integer> {
    
Optional<TbUnitPriceDetail> findByUpIdxAndUpdQuarterAndUpdHour(int upIdx, int updQuarter, int updHour);

}
