package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.OperRmtStartHist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OperRmtStartHistRepository extends JpaRepository<OperRmtStartHist, OperRmtStartHist.Key>
{
    Optional<OperRmtStartHist> findByUuid(String uuid);

    Optional<OperRmtStartHist> findFirstByOrderByTrnIdDesc();
    Optional<OperRmtStartHist> findFirstByKey_RechgstIdAndKey_RechgrIdOrderByTrnIdDesc(String rechgstId, String rechgrId);
}
