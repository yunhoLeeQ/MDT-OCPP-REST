package com.bnlsoft.ocpp.rest.mog_database;

import java.security.SecureRandom;

public class CertKeyGenerator {
    private static final String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789_-@#&*+-,.";

    public String generateCertKeyString(int length) {
        try {
            SecureRandom random = new SecureRandom();
            StringBuilder sb = new StringBuilder(length);
            for (int i = 0; i < length; i++) {
                sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
            }
            return sb.toString();
        } catch (Exception e) {
            e.printStackTrace();
            logError(e.toString());
            return "";
        }
    }

    private void logError(String errorMessage) {
        // 에러 로깅 코드를 여기에 추가합니다.
    }
}
