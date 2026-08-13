package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsDiagnostics;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CsmsDiagnosticsRepository extends JpaRepository<CsmsDiagnostics, CsmsDiagnostics.Key>
{
}
