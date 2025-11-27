package com.passwordmanager.controller;

import com.passwordmanager.db.Database;
import com.passwordmanager.security.AESUtil;
import com.passwordmanager.util.PasswordGenerator;
import com.passwordmanager.util.PasswordStrength;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;

import javax.crypto.SecretKey;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class AddPasswordController {

    @FXML
    private TextField websiteField;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private TextField passwordVisibleField;

    @FXML
    private Button toggleVisibilityBtn;

    @FXML
    private ProgressBar strengthBar;

    @FXML
    private Label strengthLabel;

    @FXML
    private Label statusLabel;


    // ------------------------------------------------------------
    // INITIALIZE
    // ------------------------------------------------------------
    @FXML
    public void initialize() {

        // Sync PasswordField → Visible TextField
        passwordField.textProperty().addListener((obs, oldV, newV) -> {
            if (!passwordVisibleField.isVisible()) {
                passwordVisibleField.setText(newV);
                updateStrengthMeter(newV);
            }
        });

        // Sync Visible TextField → PasswordField
        passwordVisibleField.textProperty().addListener((obs, oldV, newV) -> {
            if (passwordVisibleField.isVisible()) {
                passwordField.setText(newV);
                updateStrengthMeter(newV);
            }
        });

        // Initially hide visible field
        passwordVisibleField.setVisible(false);
        passwordVisibleField.setManaged(false);

        // Init strength meter
        updateStrengthMeter("");
    }


    // ------------------------------------------------------------
    // TOGGLE PASSWORD VISIBILITY
    // ------------------------------------------------------------
    @FXML
    private void onToggleVisibility() {

        boolean showing = passwordVisibleField.isVisible();

        if (showing) {
            // Switch to hidden mode
            passwordField.setText(passwordVisibleField.getText());
            passwordVisibleField.setVisible(false);
            passwordVisibleField.setManaged(false);

            passwordField.setVisible(true);
            passwordField.setManaged(true);

            toggleVisibilityBtn.setText("Show");

        } else {
            // Switch to visible mode
            passwordVisibleField.setText(passwordField.getText());
            passwordVisibleField.setVisible(true);
            passwordVisibleField.setManaged(true);

            passwordField.setVisible(false);
            passwordField.setManaged(false);

            toggleVisibilityBtn.setText("Hide");
        }
    }


    // ------------------------------------------------------------
    // STRENGTH METER
    // ------------------------------------------------------------
    private void updateStrengthMeter(String password) {

        int score = PasswordStrength.calculateScore(password); // 0–4
        strengthBar.setProgress(score / 4.0);                 // 0.0–1.0
        strengthLabel.setText(PasswordStrength.getLabel(score));

        strengthBar.getStyleClass().removeAll("weak-bar", "medium-bar", "strong-bar");

        if (score <= 1) {
            strengthBar.getStyleClass().add("weak-bar");
        } else if (score == 2) {
            strengthBar.getStyleClass().add("medium-bar");
        } else {
            strengthBar.getStyleClass().add("strong-bar");
        }
    }


    // ------------------------------------------------------------
    // GENERATE STRONG PASSWORD
    // ------------------------------------------------------------
    @FXML
    private void onGenerate() {

        String generated = PasswordGenerator.generate(12);

        passwordField.setText(generated);
        passwordVisibleField.setText(generated);

        updateStrengthMeter(generated);

        statusLabel.setText("Generated a strong password.");
    }


    // ------------------------------------------------------------
    // SAVE PASSWORD
    // ------------------------------------------------------------
    @FXML
    private void onSave() {

        String website = websiteField.getText();
        String username = usernameField.getText();

        String password = passwordField.isVisible()
                ? passwordField.getText()
                : passwordVisibleField.getText();

        if (website.isEmpty() || username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("All fields are required.");
            return;
        }

        try {
            SecretKey key = LoginSession.getAesKey();
            String encryptedPassword = AESUtil.encrypt(password, key);

            try (Connection conn = Database.getConnection()) {

                PreparedStatement stmt = conn.prepareStatement(
                        "INSERT INTO credentials (website, username, password) VALUES (?, ?, ?)"
                );

                stmt.setString(1, website);
                stmt.setString(2, username);
                stmt.setString(3, encryptedPassword);

                stmt.executeUpdate();
            }

            statusLabel.setText("Password saved successfully!");

            // Back to dashboard
            Stage stage = (Stage) statusLabel.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/passwordmanager/fxml/dashboard.fxml")
            );
            stage.setScene(new Scene(loader.load()));

        } catch (Exception e) {
            e.printStackTrace();
            statusLabel.setText("Error saving password.");
        }
    }
}
