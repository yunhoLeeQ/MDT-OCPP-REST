package com.bnlsoft.ocpp.rest.mog_database.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bnlsoft.ocpp.rest.mog_database.dto.TbCarStatus;

public interface TbCarStatusRepository extends JpaRepository<TbCarStatus, Integer> {
    
    Optional<TbCarStatus> findByChargeBoxIdAndChargePointIdAndConnectorId(String chargeBoxId, String chargePointId, String connectorId);

    Optional<TbCarStatus> findByTokenId(String tokenId);
}
