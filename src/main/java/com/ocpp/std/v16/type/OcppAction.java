package com.ocpp.std.v16.type;

import com.ocpp.std.v16.OcppConfMessage;
import com.ocpp.std.v16.OcppReqMessage;
import com.ocpp.std.v16.conf.AuthorizeConfirmation;
import com.ocpp.std.v16.conf.BootNotificationConfirmation;
import com.ocpp.std.v16.conf.CancelReservationConfirmation;
import com.ocpp.std.v16.conf.ChangeAvailabilityConfirmation;
import com.ocpp.std.v16.conf.ChangeConfigurationConfirmation;
import com.ocpp.std.v16.conf.ClearCacheConfirmation;
import com.ocpp.std.v16.conf.ClearChargingProfileConfirmation;
import com.ocpp.std.v16.conf.DataTransferConfirmation;
import com.ocpp.std.v16.conf.DiagnosticsStatusNotificationConfirmation;
import com.ocpp.std.v16.conf.FirmwareStatusNotificationConfirmation;
import com.ocpp.std.v16.conf.GetCompositeScheduleConfirmation;
import com.ocpp.std.v16.conf.GetConfigurationConfirmation;
import com.ocpp.std.v16.conf.GetDiagnosticsConfirmation;
import com.ocpp.std.v16.conf.GetLocalListVersionConfirmation;
import com.ocpp.std.v16.conf.HeartbeatConfirmation;
import com.ocpp.std.v16.conf.MeterValuesConfirmation;
import com.ocpp.std.v16.conf.RemoteStartTransactionConfirmation;
import com.ocpp.std.v16.conf.RemoteStopTransactionConfirmation;
import com.ocpp.std.v16.conf.ReserveNowConfirmation;
import com.ocpp.std.v16.conf.ResetConfirmation;
import com.ocpp.std.v16.conf.SendLocalListConfirmation;
import com.ocpp.std.v16.conf.SetChargingProfileConfirmation;
import com.ocpp.std.v16.conf.StartTransactionConfirmation;
import com.ocpp.std.v16.conf.StatusNotificationConfirmation;
import com.ocpp.std.v16.conf.StopTransactionConfirmation;
import com.ocpp.std.v16.conf.TriggerMessageConfirmation;
import com.ocpp.std.v16.conf.UnlockConnectorConfirmation;
import com.ocpp.std.v16.conf.UpdateFirmwareConfirmation;
import com.ocpp.std.v16.req.AuthorizeRequest;
import com.ocpp.std.v16.req.BootNotificationRequest;
import com.ocpp.std.v16.req.CancelReservationRequest;
import com.ocpp.std.v16.req.ChangeAvailablitiyRequest;
import com.ocpp.std.v16.req.ChangeConfigurationRequest;
import com.ocpp.std.v16.req.ClearCacheRequest;
import com.ocpp.std.v16.req.ClearChargingProfileRequest;
import com.ocpp.std.v16.req.DataTransferRequest;
import com.ocpp.std.v16.req.DiagnosticsStatusNotificationRequest;
import com.ocpp.std.v16.req.FirmwareStatusNotificationRequest;
import com.ocpp.std.v16.req.GetCompositeScheduleRequest;
import com.ocpp.std.v16.req.GetConfigurationRequest;
import com.ocpp.std.v16.req.GetDiagnosticsRequest;
import com.ocpp.std.v16.req.GetLocalListVersionRequest;
import com.ocpp.std.v16.req.HeartbeatRequest;
import com.ocpp.std.v16.req.MeterValuesRequest;
import com.ocpp.std.v16.req.RemoteStartTransactionRequest;
import com.ocpp.std.v16.req.RemoteStopTransactionRequest;
import com.ocpp.std.v16.req.ReserveNowRequest;
import com.ocpp.std.v16.req.ResetRequest;
import com.ocpp.std.v16.req.SendLocalListRequest;
import com.ocpp.std.v16.req.SetChargingProfileRequest;
import com.ocpp.std.v16.req.StartTransactionRequest;
import com.ocpp.std.v16.req.StatusNotificationRequest;
import com.ocpp.std.v16.req.StopTransactionRequest;
import com.ocpp.std.v16.req.TriggerMessageRequest;
import com.ocpp.std.v16.req.UnlockConnectorRequest;
import com.ocpp.std.v16.req.UpdateFirmwareRequest;

import java.util.Arrays;
import java.util.Optional;

public enum OcppAction
{
    Authorize(OcppOperationType.InitiatedByChargePoint, AuthorizeRequest.class, AuthorizeConfirmation.class),
    BootNotification(OcppOperationType.InitiatedByChargePoint, BootNotificationRequest.class, BootNotificationConfirmation.class),
    ChargePointDataTransfer(OcppOperationType.InitiatedByChargePoint, DataTransferRequest.class, DataTransferConfirmation.class),
    DiagnosticsStatusNotification(OcppOperationType.InitiatedByChargePoint, DiagnosticsStatusNotificationRequest.class, DiagnosticsStatusNotificationConfirmation.class),
    FirmwareStatusNotification(OcppOperationType.InitiatedByChargePoint, FirmwareStatusNotificationRequest.class, FirmwareStatusNotificationConfirmation.class),
    Heartbeat(OcppOperationType.InitiatedByChargePoint, HeartbeatRequest.class, HeartbeatConfirmation.class),
    MeterValues(OcppOperationType.InitiatedByChargePoint, MeterValuesRequest.class, MeterValuesConfirmation.class),
    StartTransaction(OcppOperationType.InitiatedByChargePoint, StartTransactionRequest.class, StartTransactionConfirmation.class),
    StatusNotification(OcppOperationType.InitiatedByChargePoint, StatusNotificationRequest.class, StatusNotificationConfirmation.class),
    StopTransaction(OcppOperationType.InitiatedByChargePoint, StopTransactionRequest.class, StopTransactionConfirmation.class),

    CancelReservation(OcppOperationType.InitiatedByCentralSystem, CancelReservationRequest.class, CancelReservationConfirmation.class),
    ChangeAvailability(OcppOperationType.InitiatedByCentralSystem, ChangeAvailablitiyRequest.class, ChangeAvailabilityConfirmation.class),
    ChangeConfiguration(OcppOperationType.InitiatedByCentralSystem, ChangeConfigurationRequest.class, ChangeConfigurationConfirmation.class),
    ClearCache(OcppOperationType.InitiatedByCentralSystem, ClearCacheRequest.class, ClearCacheConfirmation.class),
    ClearChargingProfile(OcppOperationType.InitiatedByCentralSystem, ClearChargingProfileRequest.class, ClearChargingProfileConfirmation.class),
    CentralSystemDataTransfer(OcppOperationType.InitiatedByCentralSystem, DataTransferRequest.class, DataTransferConfirmation.class),
    GetCompositeSchedule(OcppOperationType.InitiatedByCentralSystem, GetCompositeScheduleRequest.class, GetCompositeScheduleConfirmation.class),
    GetConfiguration(OcppOperationType.InitiatedByCentralSystem, GetConfigurationRequest.class, GetConfigurationConfirmation.class),
    GetDiagnostics(OcppOperationType.InitiatedByCentralSystem, GetDiagnosticsRequest.class, GetDiagnosticsConfirmation.class),
    GetLocalListVersion(OcppOperationType.InitiatedByCentralSystem, GetLocalListVersionRequest.class, GetLocalListVersionConfirmation.class),
    RemoteStartTransaction(OcppOperationType.InitiatedByCentralSystem, RemoteStartTransactionRequest.class, RemoteStartTransactionConfirmation.class),
    RemoteStopTransaction(OcppOperationType.InitiatedByCentralSystem, RemoteStopTransactionRequest.class, RemoteStopTransactionConfirmation.class),
    ReserveNow(OcppOperationType.InitiatedByCentralSystem, ReserveNowRequest.class, ReserveNowConfirmation.class),
    Reset(OcppOperationType.InitiatedByCentralSystem, ResetRequest.class, ResetConfirmation.class),
    SendLocalList(OcppOperationType.InitiatedByCentralSystem, SendLocalListRequest.class, SendLocalListConfirmation.class),
    SetChargingProfile(OcppOperationType.InitiatedByCentralSystem, SetChargingProfileRequest.class, SetChargingProfileConfirmation.class),
    TriggerMessage(OcppOperationType.InitiatedByCentralSystem, TriggerMessageRequest.class, TriggerMessageConfirmation.class),
    UnlockConnector(OcppOperationType.InitiatedByCentralSystem, UnlockConnectorRequest.class, UnlockConnectorConfirmation.class),
    UpdateFirmware(OcppOperationType.InitiatedByCentralSystem, UpdateFirmwareRequest.class, UpdateFirmwareConfirmation.class),

    UNKNOWN(OcppOperationType.InitiatedByCentralSystem, HeartbeatRequest.class, ResetConfirmation.class)
    ;

    private OcppOperationType operationType;
    private Class<? extends OcppReqMessage> reqType;
    private Class<? extends OcppConfMessage> confType;

    OcppAction(OcppOperationType operationType, Class<? extends OcppReqMessage> reqType, Class<? extends OcppConfMessage> confType)
    {
        this.operationType = operationType;
        this.reqType = reqType;
        this.confType = confType;
    }

    public OcppOperationType getOperationType()
    {
        return this.operationType;
    }

    public Class<? extends OcppReqMessage> getReqType()
    {
        return reqType;
    }

    public Class<? extends OcppConfMessage>  getConfType()
    {
        return confType;
    }

    public static Class<? extends OcppReqMessage> getReqType(OcppAction action)
    {
        return Optional.ofNullable(action)
                .map( a -> a.getReqType())
                .orElse(null);
    }

    public static Class<? extends OcppConfMessage> getConfType(OcppAction action)
    {
        return Optional.ofNullable(action)
                .map( a -> a.getConfType())
                .orElse(null);
    }

    public static OcppAction simpleNameOf(String name)
    {
        return Arrays.stream(values())
                .filter( e -> e.name().toLowerCase().equals(name) )
                .findFirst()
                .orElse(null);
    }

    public static OcppAction messageTypeOf(String typeSimpleName)
    {
        return Arrays.stream(values())
                .filter( e -> e.getReqType().getSimpleName().toLowerCase().equals(typeSimpleName) || e.getConfType().getSimpleName().toLowerCase().equals(typeSimpleName) )
                .findFirst()
                .orElse(null);
    }

    public static OcppAction reqTypeOf(Class<? extends OcppReqMessage> type)
    {
        if(type == null)
            return null;
        return Arrays.stream(values())
                .filter( e -> e.getReqType().equals(type) )
                .findFirst()
                .orElse(null);
    }

    public static OcppAction confTypeOf(Class<? extends OcppConfMessage> type)
    {
        if(type == null)
            return null;
        return Arrays.stream(values())
                .filter( e -> e.getConfType().equals(type) )
                .findFirst()
                .orElse(null);
    }
}
