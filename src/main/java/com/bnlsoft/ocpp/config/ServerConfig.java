package com.bnlsoft.ocpp.config;

import com.bnlsoft.ocpp.rest.service.impl.MessageJSONCommunicator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Component
public class ServerConfig
{
    @Value("${server.timezone}") private String localTimeZone;
    public static String timeZone;
    private static final MessageJSONCommunicator jsonComm = new MessageJSONCommunicator();

    @PostConstruct
    void init()
    {
        timeZone = this.localTimeZone;
    }

    public static ZonedDateTime now()
    {
        return ZonedDateTime.now(ZoneId.of(ServerConfig.timeZone));
    }

    public static ZonedDateTime timeOf(ZonedDateTime src)
    {
        return src == null ? now() : src.withZoneSameLocal(ZoneId.of(ServerConfig.timeZone));
    }

    public static Object makeCallError(String uniqueId, String errorCode, String errorDescription)
    {
        return jsonComm.makeCallError(uniqueId, errorCode, errorDescription);
    }

    public static <T> T unpackPayload(Object payload, Class<T> type)
    {
        return jsonComm.unpackPayload(payload, type);
    }

    public static Object packPayload(Object payload) {
        return jsonComm.packPayload(payload, false);
    }

    public static String packPretty(Object payload) {
        return jsonComm.packPretty(payload);
    }

    public static Object packPayload(Object payload, boolean excludeNull)
    {
        return jsonComm.packPayload(payload, excludeNull);
    }

    public static Object makeCallResult(String uniqueId, Object payload)
    {
        return jsonComm.makeCallResult(uniqueId, payload);
    }

    public static Object makeCall(String uniqueId, String action, Object payload)
    {
        return jsonComm.makeCall(uniqueId, action, payload);
    }

    public static Object makeCallError(String uniqueId, String errorCode, String errorDescription, Object errorDetail)
    {
        return jsonComm.makeCallError(uniqueId, errorCode, errorDescription, errorDetail);
    }
}
