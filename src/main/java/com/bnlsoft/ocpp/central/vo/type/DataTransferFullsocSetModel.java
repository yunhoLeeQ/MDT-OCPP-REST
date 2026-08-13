package com.bnlsoft.ocpp.central.vo.type;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class DataTransferFullsocSetModel implements DataTransferPayloadData
{
    private String corpId;
    private String rechgstId;
    private String rechgrId;
    private String connectorId;

    private List<DataTransferFullsocSetList> listdata;

    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    @Data
    public static class DataTransferFullsocSetList {
        private String dayType;
        private String HH00;
        private String HH01;
        private String HH02;
        private String HH03;
        private String HH04;
        private String HH05;
        private String HH06;
        private String HH07;
        private String HH08;
        private String HH09;
        private String HH10;
        private String HH11;
        private String HH12;
        private String HH13;
        private String HH14;
        private String HH15;
        private String HH16;
        private String HH17;
        private String HH18;
        private String HH19;
        private String HH20;
        private String HH21;
        private String HH22;
        private String HH23;
    }

}


