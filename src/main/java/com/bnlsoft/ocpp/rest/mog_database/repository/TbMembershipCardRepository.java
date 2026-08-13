package com.bnlsoft.ocpp.rest.mog_database.repository;

import com.bnlsoft.ocpp.rest.mog_database.dto.TbMembershipCard;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TbMembershipCardRepository extends JpaRepository<TbMembershipCard, String> {

    TbMembershipCard findByCardNumber(String cardNumber);

    // 카드번호와 상태=1인 경우 한 건만 조회
    Optional<TbMembershipCard> findFirstByCardNumberAndCardStatus(String cardNumber, String cardStatus);
}
