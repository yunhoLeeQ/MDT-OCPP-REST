package com.bnlsoft.ocpp.rest.mog_database.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bnlsoft.ocpp.rest.mog_database.dto.ChargeStation;

public interface ChargeStationRepository extends JpaRepository<ChargeStation, Integer> {
    Optional<ChargeStation> findByStationId(String sid);

    @Query(value = "SELECT COUNT(1) " +
            "FROM chargestation cs " +
            "INNER JOIN company c ON cs.companyid = c.id " +
            "WHERE cs.sid = :stationId " +
            "AND c.name_kr = :nuroCompanyName",
            nativeQuery = true)
    int countNuroStationByStationId(
            @Param("stationId") String stationId,
            @Param("nuroCompanyName") String nuroCompanyName);
}

