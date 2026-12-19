
package com.fintrack;

import com.fintrack.controller.LoginController;
import com.fintrack.session.UserSession;
import com.fintrack.view.LoginView;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        UserSession userSession = new UserSession();

        LoginView loginView = new LoginView();

        Scene scene = new Scene(
            loginView.createLoginView(),
            1000,
            650
        );

        new LoginController(
            loginView,
            stage,
            userSession
        );

        stage.setTitle("FinTrack - Login");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
