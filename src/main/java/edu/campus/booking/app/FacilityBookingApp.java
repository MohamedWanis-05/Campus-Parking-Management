package edu.campus.booking.app;

import edu.campus.booking.controller.MainController;
import edu.campus.booking.facade.CampusBookingFacade;
import edu.campus.booking.view.MainView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.Objects;

/** JavaFX application: builds the Model (facade), the View and the Controller and connects them. */
public final class FacilityBookingApp extends Application {

    @Override
    public void start(Stage stage) {
        CampusBookingFacade model = new CampusBookingFacade();
        SampleData.load(model);

        MainView view = new MainView();
        new MainController(model, view).initialize();

        Scene scene = new Scene(view, 1100, 720);
        scene.getStylesheets().add(Objects.requireNonNull(
                FacilityBookingApp.class.getResource("/edu/campus/booking/view/styles.css")).toExternalForm());
        stage.setTitle("Campus Facility Booking");
        stage.setScene(scene);
        stage.show();
    }
}
