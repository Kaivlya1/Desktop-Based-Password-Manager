package com.passwordmanager.controller;

import com.passwordmanager.db.Database;
import com.passwordmanager.security.AESUtil;
import com.passwordmanager.security.HashUtil;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;

import javax.crypto.SecretKey;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginController {

    @FXML
    private PasswordField masterPasswordField;

    @FXML
    private Label statusLabel;

    @FXML
    private void onLogin() {
        String enteredPassword = masterPasswordField.getText();

        if (enteredPassword.isEmpty()) {
            statusLabel.setText("Enter your master password.");
            return;
        }

        try (Connection conn = Database.getConnection()) {

            // Check if master password exists
            PreparedStatement stmt = conn.prepareStatement(
                    "SELECT hash, salt FROM master_password WHERE id = 1"
            );

            ResultSet rs = stmt.executeQuery();

            if (!rs.next()) {
                statusLabel.setText("Master password not set. Click Setup.");
                return;
            }

            String storedHash = rs.getString("hash");
            String storedSalt = rs.getString("salt");

            // Hash the entered password using stored salt
            String hashedInput = HashUtil.hashPassword(enteredPassword.toCharArray(), storedSalt);

            if (!hashedInput.equals(storedHash)) {
                statusLabel.setText("Incorrect password.");
                return;
            }

            // PASSWORD MATCH → Generate AES Key for later use
            SecretKey aesKey = AESUtil.deriveKey(enteredPassword.toCharArray(),
                    storedSalt.getBytes());

            // Save key into a global static variable (optional, we set it later)
            LoginSession.setAesKey(aesKey);

            // Redirect to dashboard
            Stage stage = (Stage) masterPasswordField.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/passwordmanager/fxml/dashboard.fxml"));
            stage.setScene(new Scene(loader.load()));

        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("An error occurred.");
        }
    }

    @FXML
    private void onSetup() {
        try {
            Stage stage = (Stage) masterPasswordField.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/passwordmanager/fxml/setup.fxml"));
            stage.setScene(new Scene(loader.load()));
        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Cannot open setup screen.");
        }
    }
}
