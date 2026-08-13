package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.DiagnosticsTR;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DiagnosticsTRRepository extends JpaRepository<DiagnosticsTR, DiagnosticsTR.Key>
{
}
