package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.OcppMsgTr;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OcppMsgTrRepository extends JpaRepository<OcppMsgTr, OcppMsgTr.Key>
{
}
