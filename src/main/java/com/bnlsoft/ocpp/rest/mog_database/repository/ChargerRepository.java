package com.bnlsoft.ocpp.rest.mog_database.repository;

import com.bnlsoft.ocpp.rest.mog_database.dto.Charger;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ChargerRepository extends JpaRepository<Charger, Integer> {
    Optional<Charger> findByChargerIdAndStationCodeAndOutletId(int chargerId, String stationCode, int outletId);

    List<Charger> findAllByStationCodeAndChargerId(String stationCode, int chargerId);
}

