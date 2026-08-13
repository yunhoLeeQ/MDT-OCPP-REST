package com.bnlsoft.ocpp.rest.mog_database.repository;

import com.bnlsoft.ocpp.rest.mog_database.dto.TbUsers;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TbUsersRepository extends JpaRepository<TbUsers, Long>
{
    TbUsers findByTokenId(String tokenId);
    TbUsers findByEmail(String email);
}
