package com.amritanshu.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.springframework.stereotype.Component;

@Component
public class ClientSecretHasher {

    public String hash(String rawSecret) {

        try {

            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hashed = digest.digest(rawSecret.getBytes(StandardCharsets.UTF_8));

            return bytesToHex(hashed);

        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }

    public boolean matches(String rawSecret, String storedHash) {

        String incomingHash = hash(rawSecret);

        return MessageDigest.isEqual(incomingHash.getBytes(StandardCharsets.UTF_8), storedHash.getBytes(StandardCharsets.UTF_8));
    }

    private String bytesToHex(byte[] bytes) {

        StringBuilder builder = new StringBuilder(bytes.length * 2);

        for (byte value : bytes) {
            builder.append(String.format("%02x", value));
        }

        return builder.toString();
    }
}