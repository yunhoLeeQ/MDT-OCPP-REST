package com.bnlsoft.ocpp.rest.mog_database.repository;

import com.bnlsoft.ocpp.rest.mog_database.dto.TbChargerOnlineStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TbChargerOnlineStatusRepository  extends JpaRepository<TbChargerOnlineStatus, Integer> {

    Optional<TbChargerOnlineStatus> findByCorpIdAndRechgstIdAndRechgrId(String corpId, String rechgstId, String rechgrId);

}
