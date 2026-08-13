package com.bnlsoft.ocpp.rest.ms_database.repository;

import com.bnlsoft.ocpp.rest.ms_database.dto.AuthTR;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthTRRepository extends JpaRepository<AuthTR, AuthTR.Key>
{
}
