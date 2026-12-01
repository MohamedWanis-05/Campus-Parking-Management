package edu.campus.parking.app;

import edu.campus.parking.controller.MainController;
import edu.campus.parking.facade.CampusParkingFacade;
import edu.campus.parking.view.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

/** JavaFX application: creates the Model (facade), the View and the Controller and connects them. */
public final class ParkingApp extends Application {

    @Override
    public void start(Stage stage) {
        CampusParkingFacade model = new CampusParkingFacade();
        SampleData.load(model);

        MainView view = new MainView();
        new MainController(model, view).initialize();

        Scene scene = new Scene(view, 1150, 740);
        scene.getStylesheets().add(Objects.requireNonNull(
                ParkingApp.class.getResource("/edu/campus/parking/view/styles.css")).toExternalForm());
        stage.setTitle("Campus Parking Management");
        stage.setScene(scene);
        stage.show();
    }
}
