package com.ocpp.std.v16.conf;


import com.ocpp.std.v16.OcppConfMessage;
import com.ocpp.std.v16.type.IdTagInfo;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Authorize.req의 응답으로서, 충전 포인트가 중앙시스템에게 보내는 Authorize.conf PDU의 필드 정의 를 포함한다
 */
@Data
@EqualsAndHashCode(callSuper=false)
public class AuthorizeConfirmation implements OcppConfMessage
{

	/**
	 * 선택사항. (업데이트 유형이 가득차면, 필수사 항) 승인상태, 만기일, 패런트 아이디 관련 정보포함.
	 * 차별적인 업데이트를 위해 다음이 적용 된다:
	 * 만약 이 요소가 존재하면, 이 것의 입력 사항은 현장 승인 리스트 내에 업데이트 되거 나 추가될 것이다.
	 * 만약 이 요소가 없다면, 현 장 승인 리스트 내에 해당 idTag를 위한 입력 사항은 삭제될 것이다.
	 */
	private IdTagInfo idTagInfo;

}