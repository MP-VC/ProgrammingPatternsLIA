package vanier.com.programmingpatternslia.App.Application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class ReportsFactory extends Application {

    private String fxmlPath = "";

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage stage) throws IOException {
        String path = getController();

    }

    public String getController(){
        String reportButton = "";
        switch(reportButton){
            case "Conference Overview":
                fxmlPath = "ConfOverviewReport.fxml";
                break;
            case "Conference Participant":
                fxmlPath = "ConfParticipantReport.fxml";
                break;
            case "Waiting-List":
                fxmlPath = "WaitingListReport.fxml";
                break;
            case "Participant Registration":
                fxmlPath = "ParticipantRegistrationReport.fxml";
                break;
            case "Conference Occupancy":
                fxmlPath = "ConfOccupancyReport.fxml";
                break;
            case "Unregistered Conferences":
                fxmlPath = "UnregisteredConfReport.fxml";
                break;
        }
        return fxmlPath;
    }
    

}
