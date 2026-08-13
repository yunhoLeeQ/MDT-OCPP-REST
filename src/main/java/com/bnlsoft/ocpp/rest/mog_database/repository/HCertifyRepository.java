package com.bnlsoft.ocpp.rest.mog_database.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bnlsoft.ocpp.rest.mog_database.dto.HCertify;

public interface HCertifyRepository extends JpaRepository<HCertify, Integer> {
    //HcertifyRepository 생성
    Optional<HCertify> findFirstByChargerIdAndStationCodeAndOutletIdOrderByIdDesc(int chargerId, String stationCode, int outletId);
}
