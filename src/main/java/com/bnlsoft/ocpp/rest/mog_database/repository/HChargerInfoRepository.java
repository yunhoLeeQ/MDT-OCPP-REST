package com.bnlsoft.ocpp.rest.mog_database.repository;

import com.bnlsoft.ocpp.rest.mog_database.dto.HChargerInfo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HChargerInfoRepository extends JpaRepository<HChargerInfo, Integer> {
    //HChargerInfoRepository 생성
}
