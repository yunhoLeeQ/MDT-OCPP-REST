package com.bnlsoft.ocpp.rest.mog_database.repository;

import com.bnlsoft.ocpp.rest.mog_database.dto.TbPaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TbPaymentStatusRepository extends JpaRepository<TbPaymentStatus, Integer> {
    Optional<TbPaymentStatus> findFirstByTokenIdOrderByCreatedAtDesc(String tokenId);
}
