package com.bnlsoft.ocpp.rest.ms_database.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bnlsoft.ocpp.rest.ms_database.dto.OperLocalCertMng;

public interface OperLocalCertMngRepository extends JpaRepository<OperLocalCertMng, OperLocalCertMng.Key> {
    
    Optional<OperLocalCertMng> findFirstByKey_CorpIdAndKey_RechgstIdAndKey_RechgrId(String coprID, String rechgstID, String rechgrID);
}
