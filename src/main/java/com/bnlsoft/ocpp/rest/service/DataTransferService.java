package com.bnlsoft.ocpp.rest.service;

import com.bnlsoft.ocpp.rest.vo.DataTransferRequest;
import com.bnlsoft.ocpp.rest.vo.WSServerRequest;
import org.springframework.http.ResponseEntity;

public interface DataTransferService
{
    ResponseEntity<?> dataTransferMeterValues(WSServerRequest wsReq, DataTransferRequest reqBody);

    ResponseEntity<?> dataTransferUnitPrice(WSServerRequest wsReq, DataTransferRequest reqBody);

    ResponseEntity<?> dataTransferChangemode(WSServerRequest wsReq, DataTransferRequest reqBody);

    ResponseEntity<?> dataTransferChangemodeFromWebSocket(WSServerRequest wsReq, DataTransferRequest reqBody);

    ResponseEntity<?> dataTransferStatusNotiFromWebSocket(WSServerRequest wsReq, DataTransferRequest reqBody);

    ResponseEntity<?> dataTransferPaymentFromWebSocket(WSServerRequest wsReq, DataTransferRequest reqBody);
}
