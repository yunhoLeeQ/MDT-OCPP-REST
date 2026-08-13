package com.ocpp.std.v16.type;

/**
 * BootNotification.req 응답으로 등록한 결과.
 */
public enum RegistrationStatus
{
    /**
     * 충전 포인트는 중앙시스템에 의해 수락됨
     */
    Accepted,
    /**
     * 중앙시스템은 아직 충전 포인트를 수용할 준비가 되지 않았음.
     * 중앙시스템은 메시지를 보내 정보를 검색하거나 충전 포인트를 준비할 수 있음.
     */
    Pending,
    /**
     * 충전 포인트는 중앙시스템에 의해 수락되지 않음.
     * 충전 포인트가 중앙시스템에 의해 알려지지 않을 경우 발생.
     */
    Rejected
}