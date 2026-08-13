package com.bnlsoft.ocpp.rest.ms_database.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bnlsoft.ocpp.rest.ms_database.dto.OperRechgrStatus;

public interface OperRechgrStatusRepository extends JpaRepository<OperRechgrStatus, OperRechgrStatus.Key>
{
    Optional<OperRechgrStatus> findFirstByKey_CorpIdAndKey_RechgstIdAndKey_RechgrIdAndKey_CnnctrIdOrderByRegDttmDesc(String coprID, String rechgstID, String rechgrID, String cnnctrID);

    List<OperRechgrStatus> findByKey_RechgstIdAndKey_RechgrId(String rechgstID, String rechgrID);
}
