package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.TriggerTR;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TriggerTRRepository extends JpaRepository<TriggerTR, TriggerTR.Key>
{
}
