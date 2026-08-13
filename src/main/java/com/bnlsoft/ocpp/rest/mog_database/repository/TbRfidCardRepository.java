package com.bnlsoft.ocpp.rest.mog_database.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bnlsoft.ocpp.rest.mog_database.dto.TbRfidCard;

public interface TbRfidCardRepository extends JpaRepository<TbRfidCard, Integer> {

    Optional<TbRfidCard> findByRfidNumber(String cardNumber); // 기존사용

    Optional<TbRfidCard> findByRfidNumberAndSid(String cardNumber, String sid);

    List<TbRfidCard> findBySid(String sid);

}
