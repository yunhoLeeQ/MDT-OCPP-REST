package com.ocpp.std.v16.req;

import com.ocpp.std.v16.OcppReqMessage;
import com.ocpp.std.v16.type.MeterValue;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.ZonedDateTime;

@Data
@EqualsAndHashCode(callSuper=false)
public class StopTransactionRequest implements OcppReqMessage
{
	private String idTag;
	private Integer meterStop;
	private ZonedDateTime timestamp;
	private Integer transactionId;
	private String reason;
	private MeterValue[] transactionData;

	public RestRequest toRestRequest()
	{
		return RestRequest.builder()
				.idTag(getIdTag())
				.meterStop(getMeterStop())
				.timestamp(getTimestamp())
				.transactionId(getTransactionId())
				.reason(getReason())
				.transactionData(getTransactionData())
				.build();
	}

	@Builder
	@Data
	public static class RestRequest
	{
		private String msgId;
		private String idTag;
		private Integer meterStop;
		private ZonedDateTime timestamp;
		private Integer transactionId;
		private String reason;
		private MeterValue[] transactionData;
	}


}