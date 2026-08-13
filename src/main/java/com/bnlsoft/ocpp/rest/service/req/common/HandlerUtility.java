package com.bnlsoft.ocpp.rest.service.req.common;

import java.util.HashMap;
import java.util.Optional;

import com.bnlsoft.ocpp.rest.mog_database.dto.ChargeStation;
import com.ocpp.std.v16.type.UserType;
import org.springframework.stereotype.Service;

import com.bnlsoft.ocpp.rest.mog_database.dto.Charger;
import com.bnlsoft.ocpp.rest.mog_database.repository.ChargerRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class HandlerUtility {
    private final ChargerRepository chargerRepository;

    private int chargetType = 0;
    private String chargerId = "";
    private String stationCode = "";
    private HashMap<String, String> certKeyDictionary = new HashMap<>();

    public int getChargetType() {
        return chargetType;
    }

    public HashMap<String, String> getCertKeyDictionary() {
        return certKeyDictionary;
    }

    public void setChargeType(String chargerId, String stationCode) {
        this.chargerId = chargerId;
        this.stationCode = stationCode;
        Optional<Charger> chargerOptional = chargerRepository.findByChargerIdAndStationCodeAndOutletId(Integer.parseInt(chargerId), stationCode, 1);
        chargetType = chargerOptional.map(charger -> charger.getChargeType()).orElse(19); //19 : 알 수 없음
    }

    public void setChargeType(String chargerId, String stationCode, String outletId) {
        this.chargerId = chargerId;
        this.stationCode = stationCode;
        Optional<Charger> chargerOptional = chargerRepository.findByChargerIdAndStationCodeAndOutletId(Integer.parseInt(chargerId), stationCode, Integer.parseInt(outletId));
        chargetType = chargerOptional.map(charger -> charger.getChargeType()).orElse(19); //19 : 알 수 없음
    }

    // DT_Authorize 시 K 이지만 멤버쉽 일 경우 단가 처리를 분기 하기 위한 함수
    public boolean isMemberCase(UserType userType, ChargeStation st, String tokenId) {
        return userType == UserType.K
                && st != null
                && st.getEmSID() != null
                && !st.getEmSID().isBlank()
                && tokenId != null
                && !tokenId.isBlank();
    }

    /** idTag 정규화: 접두 제거/길이 검사/숫자검증 등 프로젝트 규칙에 맞춰 구현 */
    public Optional<String> normalizeIdTag(String raw) {
        // 예시: 첫 글자 접두어(K 등) 제거. 길이/패턴 검증 추가.
        if (raw.length() <= 1) return Optional.empty();
        String s = raw.substring(1).trim();
        return s.isEmpty() ? Optional.empty() : Optional.of(s);
    }

    public Optional<Integer> tryParseInt(String s) {
        try { return Optional.of(Integer.parseInt(s)); }
        catch (Exception e) { return Optional.empty(); }
    }
}
