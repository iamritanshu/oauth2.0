package com.amritanshu.auth.service;

import java.security.SecureRandom;
import org.springframework.stereotype.Component;

@Component
public class ClientCredentialGenerator {

    private static final char[] BASE62 = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz".toCharArray();
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    public String generateClientId() {
        return "ci_" + randomBase62(28);
    }

    public String generateClientSecret() {
        return "cs_live_" + randomBase62(48);
    }

    private String randomBase62(int length) {
        StringBuilder value = new StringBuilder(length);
        for (int index = 0; index < length; index++) {
            value.append(BASE62[SECURE_RANDOM.nextInt(BASE62.length)]);
        }
        return value.toString();
    }
}
