package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.OperRmtCntrlHist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OperRmtCntrlHistRepository extends JpaRepository<OperRmtCntrlHist, OperRmtCntrlHist.Key>
{
    Optional<OperRmtCntrlHist> findByKey_Uuid(String uuid);
}
