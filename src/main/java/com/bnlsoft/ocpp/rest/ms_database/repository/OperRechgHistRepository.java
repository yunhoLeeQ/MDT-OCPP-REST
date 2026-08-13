package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.OperRechgHist;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OperRechgHistRepository extends JpaRepository<OperRechgHist, OperRechgHist.Key>
{
    Optional<OperRechgHist> findFirstByKey_CorpIDAndKey_RechgstIDAndKey_RechgrIDAndKey_CnnctrIDOrderByRegDttmDesc(String coprID, String rechgstID, String rechgrID, String cnnctrID);
}
