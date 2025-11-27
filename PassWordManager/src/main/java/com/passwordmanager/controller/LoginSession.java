package com.passwordmanager.controller;

import javax.crypto.SecretKey;

public class LoginSession {
    private static SecretKey aesKey;

    public static void setAesKey(SecretKey key) {
        aesKey = key;
    }

    public static SecretKey getAesKey() {
        return aesKey;
    }
}
