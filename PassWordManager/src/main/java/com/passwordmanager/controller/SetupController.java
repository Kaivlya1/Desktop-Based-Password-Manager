package com.passwordmanager.controller;

import com.passwordmanager.db.Database;
import com.passwordmanager.security.HashUtil;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class SetupController {

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmField;

    @FXML
    private Label statusLabel;

    @FXML
    private void onCreateMaster() {
        String pwd = passwordField.getText();
        String confirm = confirmField.getText();

        if (pwd.isEmpty() || confirm.isEmpty()) {
            statusLabel.setText("Both fields are required.");
            return;
        }

        if (!pwd.equals(confirm)) {
            statusLabel.setText("Passwords do not match.");
            return;
        }

        try {
            // Generate salt
            String salt = HashUtil.generateSalt();

            // Hash password
            String hash = HashUtil.hashPassword(pwd.toCharArray(), salt);

            // Save salt + hash into database
            try (Connection conn = Database.getConnection()) {
                PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO master_password (id, hash, salt) VALUES (1, ?, ?)"
                );

                stmt.setString(1, hash);
                stmt.setString(2, salt);
                stmt.executeUpdate();
            }

            statusLabel.setText("Master password created successfully!");

            // Redirect to login screen
            Stage stage = (Stage) statusLabel.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/passwordmanager/fxml/login.fxml"));
            stage.setScene(new Scene(loader.load()));

        } catch (Exception e) {
            statusLabel.setText("Error saving password.");
            e.printStackTrace();
        }
    }
}
