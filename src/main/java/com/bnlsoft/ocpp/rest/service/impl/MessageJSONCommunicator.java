package com.bnlsoft.ocpp.rest.service.impl;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.ZonedDateTime;

@Slf4j
@Service
public class MessageJSONCommunicator
{
    private static final String CALL_FORMAT = "[2,\"%s\",\"%s\",%s]";
    private static final String CALLRESULT_FORMAT = "[3,\"%s\",%s]";
    private static final String REMOTE_CALL_FORMAT = "[2,\"%s\",\"%s\",%s]";
    private static final String CALLERROR_FORMAT = "[4,\"%s\",\"%s\",\"%s\",%s]";
    private static final Gson gson;
    private static final Gson gsonExcludeNull;
    private static final Gson gsonPretty;

    static {
        gson = genericGsonBuilder().serializeNulls().create();
        gsonExcludeNull = genericGsonBuilder().create();
        gsonPretty = genericGsonBuilder().setPrettyPrinting().create();
    }

    private static GsonBuilder genericGsonBuilder()
    {
        return new GsonBuilder()
                .registerTypeAdapter(ZonedDateTime.class, new ZonedDateTimeSerializer())
                .addSerializationExclusionStrategy(new ExclusionStrategy() {
                    @Override
                    public boolean shouldSkipClass(Class<?> clazz) {
                        return false;
                    }

                    @Override
                    public boolean shouldSkipField(FieldAttributes field) {
                        return field.getAnnotation(Exclude.class) != null;
                    }
                })
                .disableHtmlEscaping()
                .setLenient();
    }

    public <T> T unpackPayload(Object payload, Class<T> type) {
        return payload == null ? null : gson.fromJson(payload.toString(), type);
    }

    public Object packPayload(Object payload) {
        return packPayload(payload, false);
    }

    public Object packPayload(Object payload, boolean excludeNull) {
        return (excludeNull ? gsonExcludeNull : gson).toJson(payload);
    }

    public String packPretty(Object payload)
    {
        return gsonPretty.toJson(payload).toString();
    }

    public Object makeCallResult(String uniqueId, Object payload) {
        return String.format(CALLRESULT_FORMAT, uniqueId, payload);
    }

    public Object makeRemoteCallResult(String Action, String uniqueId, Object payload) {
        return String.format(REMOTE_CALL_FORMAT, uniqueId, Action, payload);
    }

    public Object makeCall(String uniqueId, String action, Object payload) {
        return String.format(CALL_FORMAT, uniqueId, action, payload);
    }

    public Object makeCallError(String uniqueId, String errorCode, String errorDescription) {
        return String.format(CALLERROR_FORMAT, uniqueId, errorCode, errorDescription, "{}");
    }

    public Object makeCallError(String uniqueId, String errorCode, String errorDescription, Object errorDetail) {
        return String.format(CALLERROR_FORMAT, uniqueId, errorCode, errorDescription, errorDetail == null ? "{}" : errorDetail);
    }
}