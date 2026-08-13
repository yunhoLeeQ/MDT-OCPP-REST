package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.OperSeqRechgHist;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface OperSeqRechgHistRepository extends JpaRepository<OperSeqRechgHist, OperSeqRechgHist.Key>
{
    Optional<OperSeqRechgHist> findByUuid(String uuid);

    Optional<OperSeqRechgHist> findFirstByOrderByTrnIdDesc();
    Optional<OperSeqRechgHist> findFirstByKey_RechgstIdAndKey_RechgrIdOrderByTrnIdDesc(String rechgstId, String rechgrId);

    Optional<OperSeqRechgHist> findByKeyRechgstIdAndKeyRechgrIdAndKeyCnnctrIdAndTrnId(String rechgstId, String rechgrId, String cnnctrId, Integer trnId);
}
