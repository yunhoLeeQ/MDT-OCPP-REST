package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.CsmsTrigger;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CsmsTriggerRepository extends JpaRepository<CsmsTrigger, CsmsTrigger.Key>
{
}
