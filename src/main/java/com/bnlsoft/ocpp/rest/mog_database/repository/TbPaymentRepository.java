package com.bnlsoft.ocpp.rest.mog_database.repository;

import com.bnlsoft.ocpp.rest.mog_database.dto.TbPayment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TbPaymentRepository extends JpaRepository<TbPayment, String> {
    // tokenId와 cardDelegate = 'Y' 조건으로 첫 행만 조회 (LIMIT 1)
    Optional<TbPayment> findFirstByTokenIdAndCardDelegate(String tokenId, String cardDelegate);
}
