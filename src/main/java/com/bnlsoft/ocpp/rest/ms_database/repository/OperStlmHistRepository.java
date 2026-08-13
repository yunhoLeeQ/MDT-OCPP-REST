package com.bnlsoft.ocpp.rest.ms_database.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bnlsoft.ocpp.rest.ms_database.dto.OperStlmHist;

public interface OperStlmHistRepository extends JpaRepository<OperStlmHist, OperStlmHist.Key>
{
    Optional<OperStlmHist> findFirstByKey_StlmStatusAndRechgstIdAndRechgrIdAndCnnctrIdAndTrnIdOrderByKey_StlmReqDttmDesc(String stlmStatus, String rechgstID, String rechgrID, String cnnctrID, int trnID);
}
