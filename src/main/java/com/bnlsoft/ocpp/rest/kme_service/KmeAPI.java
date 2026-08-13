package com.bnlsoft.ocpp.rest.kme_service;

public interface KmeAPI {
    public String getParameters(String[] args);
    public Boolean callAPI(String url,String args);
}