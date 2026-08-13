package com.bnlsoft.ocpp.rest.ms_database.dto.domain;

/** 요청트리거 - triggerMessage.req(requestedMessage) */
public enum TriggerRequestMessage
{
    BootNotification,
    DiagnosticsStatusNotification,
    FirmwareStatusNotification,
    Hearbeat,
    MeterValues,
    StatusNotification
}
