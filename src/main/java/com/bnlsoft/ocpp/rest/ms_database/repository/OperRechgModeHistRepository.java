package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.OperRechgModeHist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OperRechgModeHistRepository extends JpaRepository<OperRechgModeHist, OperRechgModeHist.Key>
{
    Optional<OperRechgModeHist> findByUuid(String uuid);
}
