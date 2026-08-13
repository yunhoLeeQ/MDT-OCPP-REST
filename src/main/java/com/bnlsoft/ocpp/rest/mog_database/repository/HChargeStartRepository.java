package com.bnlsoft.ocpp.rest.mog_database.repository;

import com.bnlsoft.ocpp.rest.mog_database.dto.HChargeStart;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HChargeStartRepository extends JpaRepository<HChargeStart, Integer> {
    //HChargeStartRepository 생성
}
