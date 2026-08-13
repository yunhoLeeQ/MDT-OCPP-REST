package com.bnlsoft.ocpp.rest.mog_database.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bnlsoft.ocpp.rest.mog_database.dto.TbPaymentDetails;

public interface TbPaymentDetailsRepository extends JpaRepository<TbPaymentDetails, Integer> {
    
    Optional<TbPaymentDetails> findFirstByChargeBoxIdAndChargePointIdAndConnectorIdAndTransactionIdOrderByCreatedAtDesc(String chargeBoxId, String chargePointId, String connectorId, Integer transactionId);

}
