package com.bnlsoft.ocpp.rest.mog_database.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bnlsoft.ocpp.rest.mog_database.dto.TbPaymentCancelRepay;

public interface TbPaymentCancelRepayRepository extends JpaRepository<TbPaymentCancelRepay, Integer> {
    
}
