package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsFirmware;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CsmsFirmwareRepository extends JpaRepository<CsmsFirmware, CsmsFirmware.Key>
{
}
