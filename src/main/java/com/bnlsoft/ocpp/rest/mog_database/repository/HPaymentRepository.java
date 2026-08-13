package com.bnlsoft.ocpp.rest.mog_database.repository;

import com.bnlsoft.ocpp.rest.mog_database.dto.HPayment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HPaymentRepository extends JpaRepository<HPayment, Integer> {
    //HPaymentRepository 생성
}
