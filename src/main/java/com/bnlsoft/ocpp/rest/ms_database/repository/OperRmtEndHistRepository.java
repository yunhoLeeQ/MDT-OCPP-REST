package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.OperRmtEndHist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OperRmtEndHistRepository extends JpaRepository<OperRmtEndHist, OperRmtEndHist.Key>
{
    Optional<OperRmtEndHist> findByUuid(String uuid);
}
