package com.ocpp.std.v16.conf;

import com.ocpp.std.v16.OcppConfMessage;
import com.ocpp.std.v16.type.DataTransferStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@AllArgsConstructor
@EqualsAndHashCode(callSuper=false)
public class DataTransferConfirmation implements OcppConfMessage
{
    public DataTransferConfirmation()
    {
        this.status = DataTransferStatus.Rejected;
        this.data = "{}";
    }

    private DataTransferStatus status;
    private String data;
}