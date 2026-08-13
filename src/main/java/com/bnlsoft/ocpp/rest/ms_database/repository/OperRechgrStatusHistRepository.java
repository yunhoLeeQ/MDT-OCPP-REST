package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.OperRechgrStatusHist;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OperRechgrStatusHistRepository extends JpaRepository<OperRechgrStatusHist, OperRechgrStatusHist.Key>
{
}
