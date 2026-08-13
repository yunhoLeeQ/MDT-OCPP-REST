package com.bnlsoft.ocpp.rest.service;

import com.bnlsoft.ocpp.rest.mog_database.repository.ChargeStationRepository;
import com.bnlsoft.ocpp.rest.service.sdk.ReqHandleInfo;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NuroService {

    private static final String NURO_COMPANY_NAME = "뉴로모빌리티";

    private final ChargeStationRepository chargeStationRepository;

    public boolean isNuro(ReqHandleInfo<?> info, String chargeBox) {
        try {
            int count = chargeStationRepository.countNuroStationByStationId(chargeBox, NURO_COMPANY_NAME);
            boolean isNuro = count > 0;

            info.addHandleAdditionalInfo("isNuro", isNuro);
            return isNuro;
        } catch (Exception e) {
            info.addHandleAdditionalInfo("isNuro", e.toString());
            return false;
        }
    }
}
