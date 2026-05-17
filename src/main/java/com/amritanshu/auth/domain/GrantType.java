package com.amritanshu.auth.domain;

public enum GrantType {
    CLIENT_CREDENTIALS("client_credentials"),
    PASSWORD("password"),
    REFRESH_TOKEN("refresh_token");

    private final String value;

    GrantType(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    public static GrantType from(String value) {
        for (GrantType grantType : values()) {
            if (grantType.value.equalsIgnoreCase(value)) {
                return grantType;
            }
        }
        throw new IllegalArgumentException("Unsupported grant type: " + value);
    }
}
