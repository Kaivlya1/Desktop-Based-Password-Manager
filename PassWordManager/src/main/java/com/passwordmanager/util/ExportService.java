package com.passwordmanager.util;

import com.passwordmanager.db.Database;
import com.passwordmanager.controller.LoginSession;
import com.passwordmanager.security.AESUtil;
import com.passwordmanager.model.PasswordEntry;

import javax.crypto.SecretKey;
import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.json.JSONArray;
import org.json.JSONObject;

public class ExportService {

    /**
     * Export all credentials into an encrypted .pmvault file.
     * The file content is AES-encrypted JSON (Base64 inside file).
     *
     * Only the current master password (LoginSession.getAesKey()) can decrypt it.
     */
    public static void exportVault(File outFile) throws Exception {
        // AES key from the current logged-in session
        SecretKey key = LoginSession.getAesKey();
        if (key == null) throw new IllegalStateException("No AES key in session. Login first.");

        // Read DB rows and build JSON array
        JSONArray arr = new JSONArray();
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT website, username, password FROM credentials")) {

            while (rs.next()) {
                JSONObject obj = new JSONObject();
                obj.put("website", rs.getString("website"));
                obj.put("username", rs.getString("username"));
                obj.put("password", rs.getString("password")); // encrypted string stored in DB
                arr.put(obj);
            }
        }

        String json = arr.toString(2); // pretty-printed JSON

        // Encrypt JSON using AESUtil -> returns Base64(iv + ciphertext)
        String encrypted = AESUtil.encrypt(json, key);

        // Write encrypted string to file (UTF-8)
        try (FileOutputStream fos = new FileOutputStream(outFile)) {
            fos.write(encrypted.getBytes(StandardCharsets.UTF_8));
        }
    }
}
