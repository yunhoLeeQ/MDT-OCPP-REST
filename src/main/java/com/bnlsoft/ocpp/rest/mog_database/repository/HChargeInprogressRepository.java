package com.bnlsoft.ocpp.rest.mog_database.repository;

import com.bnlsoft.ocpp.rest.mog_database.dto.HChargeInprogress;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HChargeInprogressRepository extends JpaRepository<HChargeInprogress, Integer> {
}
