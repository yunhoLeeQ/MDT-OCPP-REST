package com.bnlsoft.ocpp.rest.mog_database.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bnlsoft.ocpp.rest.mog_database.dto.TbPaymentApprove;

public interface TbPaymentApproveRepository extends JpaRepository<TbPaymentApprove, Integer> {
    
    Optional<TbPaymentApprove> findByChargeBoxIdAndChargePointIdAndConnectorIdAndTransactionId(String chargeBoxId, String chargePointId, String connectorId, Integer transactionId);

    Optional<TbPaymentApprove> findFirstByChargeBoxIdAndChargePointIdAndConnectorIdAndTransactionIdOrderByPayDateDescPayTimeDesc(String chargeBoxId, String chargePointId, String connectorId, Integer transactionId);
}
