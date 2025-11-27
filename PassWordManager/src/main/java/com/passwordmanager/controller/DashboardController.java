package com.passwordmanager.controller;

import com.passwordmanager.db.Database;
import com.passwordmanager.model.PasswordEntry;
import com.passwordmanager.security.AESUtil;
import com.passwordmanager.util.ExportService;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javax.crypto.SecretKey;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class DashboardController {

    @FXML
    private TableView<PasswordEntry> table;

    @FXML
    private TableColumn<PasswordEntry, String> websiteCol;

    @FXML
    private TableColumn<PasswordEntry, String> usernameCol;

    private ObservableList<PasswordEntry> passwordList = FXCollections.observableArrayList();


    // ------------------------------------------------------------
    // INITIALIZE TABLE
    // ------------------------------------------------------------
    public void initialize() {
        websiteCol.setCellValueFactory(new PropertyValueFactory<>("website"));
        usernameCol.setCellValueFactory(new PropertyValueFactory<>("username"));

        loadPasswords();
    }


    // ------------------------------------------------------------
    // LOAD PASSWORDS
    // ------------------------------------------------------------
    private void loadPasswords() {
        passwordList.clear();

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery("SELECT id, website, username, password FROM credentials");

            while (rs.next()) {
                passwordList.add(new PasswordEntry(
                        rs.getInt("id"),
                        rs.getString("website"),
                        rs.getString("username"),
                        rs.getString("password")
                ));
            }

            table.setItems(passwordList);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // ------------------------------------------------------------
    // OPEN ADD PASSWORD SCREEN
    // ------------------------------------------------------------
    @FXML
    private void onAddPassword() {
        try {
            Stage stage = (Stage) table.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/passwordmanager/fxml/add_password.fxml")
            );
            stage.setScene(new Scene(loader.load()));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    // ------------------------------------------------------------
    // DELETE SELECTED ENTRY
    // ------------------------------------------------------------
    @FXML
    private void onDelete() {
        PasswordEntry selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showAlert("No entry selected.", Alert.AlertType.WARNING);
            return;
        }

        try (Connection conn = Database.getConnection()) {

            PreparedStatement stmt = conn.prepareStatement(
                    "DELETE FROM credentials WHERE id = ?"
            );

            stmt.setInt(1, selected.getId());
            stmt.executeUpdate();

            loadPasswords();
            showAlert("Entry deleted successfully.", Alert.AlertType.INFORMATION);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error deleting entry:\n" + e.getMessage(), Alert.AlertType.ERROR);
        }
    }


    // ------------------------------------------------------------
    // COPY USERNAME
    // ------------------------------------------------------------
    @FXML
    private void onCopyUsername() {
        PasswordEntry selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No entry selected.", Alert.AlertType.WARNING);
            return;
        }

        ClipboardContent content = new ClipboardContent();
        content.putString(selected.getUsername());
        Clipboard.getSystemClipboard().setContent(content);

        showAlert("Username copied to clipboard.", Alert.AlertType.INFORMATION);
    }


    // ------------------------------------------------------------
    // COPY PASSWORD (DECRYPT FIRST)
    // ------------------------------------------------------------
    @FXML
    private void onCopyPassword() {
        PasswordEntry selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("No entry selected.", Alert.AlertType.WARNING);
            return;
        }

        try {
            SecretKey key = LoginSession.getAesKey();
            String decrypted = AESUtil.decrypt(selected.getPassword(), key);

            ClipboardContent content = new ClipboardContent();
            content.putString(decrypted);
            Clipboard.getSystemClipboard().setContent(content);

            showAlert("Password copied.", Alert.AlertType.INFORMATION);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error decrypting password.", Alert.AlertType.ERROR);
        }
    }


    // ------------------------------------------------------------
    // EXPORT VAULT (.pmvault)
    // ------------------------------------------------------------
    @FXML
    private void onExportVault() {
        try {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Export Encrypted Vault");
            chooser.setInitialFileName("passwords.pmvault");

            chooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("Password Vault (*.pmvault)", "*.pmvault")
            );

            File file = chooser.showSaveDialog(table.getScene().getWindow());
            if (file == null) return;

            ExportService.exportVault(file);

            showAlert("Vault exported successfully:\n" + file.getAbsolutePath(),
                    Alert.AlertType.INFORMATION);

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Export failed:\n" + e.getMessage(), Alert.AlertType.ERROR);
        }
    }


    // ------------------------------------------------------------
    // HELPER ALERT FUNCTION
    // ------------------------------------------------------------
    private void showAlert(String message, Alert.AlertType type) {
        Alert a = new Alert(type);
        a.setTitle(null);
        a.setHeaderText(null);
        a.setContentText(message);
        a.show();
    }
}
