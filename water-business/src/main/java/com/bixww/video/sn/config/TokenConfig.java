package com.bixww.video.sn.config;

import java.util.UUID;

public class TokenConfig {

    public static final String USERNAME = "demo";
    // Base64 placeholder for "CHANGE_ME" — replace in real deployments
    public static final String PASSWORD = "Q0hBTkdFX01F";
    public static final String GRANT_TYPE = "password";
    public static final String Authorization = "Basic REVNTzpDSEFOR0VfTUU=";
    public static String getUUID(){
        UUID uuid = UUID.randomUUID();
        return uuid.toString();
    }
}
