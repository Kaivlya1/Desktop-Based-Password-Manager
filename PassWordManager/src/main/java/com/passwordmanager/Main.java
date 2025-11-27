package com.passwordmanager;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) throws Exception {

        // Initialize DB
        com.passwordmanager.db.Database.initialize();

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/passwordmanager/fxml/login.fxml")
        );

        Scene scene = new Scene(loader.load());

        // --------------------------------------------------
        //  ADD GLOBAL CSS HERE (MAIN FIX)
        // --------------------------------------------------
        scene.getStylesheets().add(
                getClass().getResource("/com/passwordmanager/css/app.css").toExternalForm()
        );

        stage.setTitle("Password Manager - Login");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
