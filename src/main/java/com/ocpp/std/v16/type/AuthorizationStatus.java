package com.ocpp.std.v16.type;

public enum AuthorizationStatus
{
    /**
     * 식별자가 충전을 허락한다.
     */
    Accepted,
    /**
     * 식별자가 차단되어졌다. 충전 비허가.
     */
    Blocked,
    /**
     * 식별자가 만기되었다. 충전 비허가.
     */
    Expired,
    /**
     * 식별자를 알 수 없다. 충전 비허가.
     */
    Invalid,
    /**
     * 식별자가 다른 트랜잭션에 이미 연결되어 있고 다수의 트랜잭션들은 허락 되지 않음. (오직 StartTransacion.req와 관련)
     */
    ConcurrentTx
}