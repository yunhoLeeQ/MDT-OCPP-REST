package com.bnlsoft.ocpp.rest.mog_database.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bnlsoft.ocpp.rest.mog_database.dto.TbUserAuth;

public interface TbUserAuthRepository extends JpaRepository<TbUserAuth, String> {
   
    Optional<TbUserAuth> findByUserCardNo(String idTag);
}
