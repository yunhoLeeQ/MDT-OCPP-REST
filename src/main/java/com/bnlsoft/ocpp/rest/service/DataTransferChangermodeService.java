package com.bnlsoft.ocpp.rest.service;

import com.bnlsoft.ocpp.central.vo.CentralDataTransferChangemodeRemoteRequest;
import org.springframework.http.ResponseEntity;

public interface DataTransferChangermodeService
{
    ResponseEntity<?> dataTransferChangemode(CentralDataTransferChangemodeRemoteRequest reqBody);
}
