package com.bnlsoft.ocpp.rest.mog_database.repository;

import com.bnlsoft.ocpp.rest.mog_database.dto.HChargeComplete;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HChargeCompleteRepository extends JpaRepository<HChargeComplete, Integer> {
    //HChargeCompleteRepository 생성
}
