package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.OperBrrHist;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OperBrrHistRepository extends JpaRepository<OperBrrHist, OperBrrHist.Key>
{
    Optional<OperBrrHist> findFirstByKey_CorpIDAndKey_RechgstIDAndKey_RechgrIDAndKey_CnnctrIDOrderByRegDttmDesc(String coprID, String rechgstID, String rechgrID, String cnnctrID);
}
