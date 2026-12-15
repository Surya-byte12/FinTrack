
package com.fintrack;

import com.fintrack.view.DashboardView;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        DashboardView dashboard = new DashboardView();

        Scene scene = new Scene(
            dashboard.createDashboard(),
            1100,
            700
        );

        stage.setTitle("FinTrack - Personal Finance System");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
