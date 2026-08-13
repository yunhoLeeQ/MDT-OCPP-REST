package com.ocpp.std.v16.type;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.ZonedDateTime;

/**
 * 식별자에 대한 상태정보 포함 허가, 시작 트랜잭션, 중지 트랜잭션 응답에 반환된다
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IdTagInfo
{
    /**
     * 선택사항. IdTag가 승인 캐시로부터 제거된 날짜 포함
     */
    private ZonedDateTime expiryDate;
    /**
     * 선택사항. 부모-식별자 포함
     */
    private String parentIdTag;
    /**
     * 필수사항. idTag가 중앙시스템에 의해 수락되었는지 여부포함
     */
    private AuthorizationStatus status;

    public IdTagInfo(AuthorizationStatus status)
    {
        setStatus(status);
    }

    private void setStatusString(String status)
    {
        try
        {
            this.status = AuthorizationStatus.valueOf(status);
        }
        catch (IllegalArgumentException e)
        {
            this.status = AuthorizationStatus.Accepted;
        }
    }
}
