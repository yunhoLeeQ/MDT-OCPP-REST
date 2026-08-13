package com.ocpp.std.v16.conf;

import com.ocpp.std.v16.OcppConfMessage;
import com.ocpp.std.v16.type.IdTagInfo;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper=false)
public class StartTransactionConfirmation implements OcppConfMessage
{
	private IdTagInfo idTagInfo;
	private Integer transactionId;
}
