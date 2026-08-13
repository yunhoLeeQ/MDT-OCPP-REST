package com.bnlsoft.ocpp.rest.service;

import lombok.Data;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

@Data
public class RestErrorResponse
{
    private String errorCode;
    private String errorMessage;

    public RestErrorResponse(HttpServerErrorException e)
    {
        this.errorCode = e.getStatusCode().toString();
        this.errorMessage = e.getResponseBodyAsString();
    }

    public RestErrorResponse(HttpClientErrorException e)
    {
        this.errorCode = e.getStatusCode().toString();
        this.errorMessage = e.getResponseBodyAsString();
    }
}
