package com.bnlsoft.ocpp.rest.mog_database.repository;

import com.bnlsoft.ocpp.rest.mog_database.dto.TbNuroUsers;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TbNuroUsersRepository extends JpaRepository<TbNuroUsers, String> {
    boolean existsByTokenId(String tokenId);

    // tb_users.token_id가 이메일/숫자/문자열 등 혼재하므로
    // 충전기가 보낸 값이 token_id 직접 일치하거나 email 컬럼과 일치하는 경우 모두 처리
    @Query("SELECT COUNT(n) > 0 FROM TbNuroUsers n JOIN TbUsers u ON n.tokenId = u.tokenId " +
           "WHERE u.tokenId = :value OR u.email = :value")
    boolean existsByTokenIdOrEmail(@Param("value") String value);
}
