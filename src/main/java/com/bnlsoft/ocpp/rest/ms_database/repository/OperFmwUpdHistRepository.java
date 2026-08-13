package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.OperFmwUpdHist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OperFmwUpdHistRepository extends JpaRepository<OperFmwUpdHist, OperFmwUpdHist.Key>
{
    Optional<OperFmwUpdHist> findByUuid(String uuid);
    
    Optional<OperFmwUpdHist> findFirstByKey_CorpIDAndKey_RechgstIDAndKey_RechgrIDOrderByRegDttmDesc(String coprID, String rechgstID, String rechgrID);
}
