package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CsmsConfigurationRepository extends JpaRepository<CsmsConfiguration, CsmsConfiguration.Key>
{
}
