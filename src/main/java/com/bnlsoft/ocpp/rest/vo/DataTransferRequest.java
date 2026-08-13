package com.bnlsoft.ocpp.rest.vo;

import com.bnlsoft.ocpp.config.ServerConfig;
import com.bnlsoft.ocpp.rest.ms_database.dto.SpStatusModRegResult;
import com.bnlsoft.ocpp.central.vo.type.DataTransferChangeModeModel;
import com.bnlsoft.ocpp.central.vo.type.DataTransferMeterValuesModel;
import com.bnlsoft.ocpp.central.vo.type.DataTransferPayloadData;
import com.bnlsoft.ocpp.central.vo.type.DataTransferPaymentModel;
import com.bnlsoft.ocpp.central.vo.type.DataTransferStatusNotiModel;
import com.bnlsoft.ocpp.central.vo.type.DataTransferUnitPriceModel;
import com.ocpp.std.v16.type.DataTransferStatus;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.util.StringUtils;

import java.time.ZonedDateTime;

@Builder
@Data
@EqualsAndHashCode(callSuper=false)
public class DataTransferRequest extends WSServerRequest
{
    private String msgId;
    private String vendorId;
    private String messageId;
    private String data;
    private DataTransferPayloadData payloadData;
    private int connectorId;
    private String status;
    private ZonedDateTime cntrlExcnDttm;

    public void setMessageId(String messageId)
    {
        this.messageId = messageId;
        initatePayloadData();
    }

    public void setData(String data)
    {
        this.data = data;
        initatePayloadData();
    }

    public void initatePayloadData()
    {

        if(!StringUtils.hasText(messageId) || !StringUtils.hasText(data))
            return;

        switch(messageId)
        {
            case "MeterValues":
                this.payloadData = ServerConfig.unpackPayload(data, DataTransferMeterValuesModel.class);
                break;
            case "unitpirce.req":
                this.payloadData = ServerConfig.unpackPayload(data, DataTransferUnitPriceModel.class);
                break;
            case "changemode.req":
                this.payloadData = ServerConfig.unpackPayload(data, DataTransferChangeModeModel.class);
                break;
            case "statusnoti":
                this.payloadData = ServerConfig.unpackPayload(data, DataTransferStatusNotiModel.class);
                break;
            case "payment":
                this.payloadData = ServerConfig.unpackPayload(data, DataTransferPaymentModel.class);
                break;
        }
    }

    public DataTransferPayloadData getPayloadData()
    {
        if( payloadData == null )
            initatePayloadData();
        return payloadData;
    }

    public Response toResponse(DataTransferStatus status, String data)
    {
        return Response.builder()
                .status(status)
                .data(data)
                .msgId(getMsgId())
                .build();
    }

    public WebSocketMessage toWebSocketResponse(DataTransferStatus status, String data)
    {
        return WebSocketMessage.builder()
                .status(status)
                .data(data)
                .build();
    }

    public WebSocketMessage toWebSocketResponse(SpStatusModRegResult spResult)
    {
        return WebSocketMessage.builder()
                .status(spResult == null ? DataTransferStatus.Rejected : DataTransferStatus.Accepted)
                .data(spResult == null ? "{}" : ServerConfig.packPayload(spResult).toString())
                .build();
    }

    @Builder
    @Data
    public static class Response
    {
        private String msgId;
        private DataTransferStatus status;
        private String data;
    }

    @Builder
    @Data
    public static class WebSocketMessage
    {
        private DataTransferStatus status;
        private String data;
    }
}
