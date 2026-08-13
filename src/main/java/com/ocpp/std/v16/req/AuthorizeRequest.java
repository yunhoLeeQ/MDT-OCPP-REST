package com.ocpp.std.v16.req;

import com.ocpp.std.v16.OcppReqMessage;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 충전 포인트가 중앙시스템에게 보내는 Authorize.req PDU의 필드 정의
 */
@Data
@EqualsAndHashCode(callSuper=false)
public class AuthorizeRequest implements OcppReqMessage
{
	/**
	 * 필수사항. 이 승인이 적용되는 식별자.
	 */
	private String idTag;
}
