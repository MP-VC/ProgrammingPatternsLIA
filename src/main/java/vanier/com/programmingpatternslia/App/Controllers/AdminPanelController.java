package vanier.com.programmingpatternslia.App.Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import vanier.com.programmingpatternslia.App.Application.ConfCreateApplication;

import java.io.IOException;

public class AdminPanelController {
    @FXML
    public Button viewReportsButton, createConfButton, manageConfButton;

    @FXML
    public void createConf(ActionEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(ConfCreateApplication.class.getResource("ConfCreate.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        Stage stage = new Stage();
        stage.setTitle("Create Conference");
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    public void manageConf(ActionEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(ConfCreateApplication.class.getResource("ConfManagement.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        Stage stage = new Stage();
        stage.setTitle("Manage Conferences");
        stage.setScene(scene);
        stage.show();
    }

    @FXML
    public void viewReports(ActionEvent event) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(ConfCreateApplication.class.getResource("Reports.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 320, 240);
        Stage stage = new Stage();
        stage.setTitle("View Administrative Reports");
        stage.setScene(scene);
        stage.show();
    }
}
