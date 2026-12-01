package edu.campus.parking.view;

import edu.campus.parking.model.Driver;
import edu.campus.parking.model.ParkingSpace;
import edu.campus.parking.model.Vehicle;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.time.LocalTime;

/** View: form to request a reservation. */
public final class ReservationFormView extends VBox {
    public final ComboBox<Driver> driver = new ComboBox<>();
    public final Label policyInfo = new Label();
    public final ComboBox<Vehicle> vehicle = new ComboBox<>();
    public final ComboBox<ParkingSpace> space = new ComboBox<>();
    public final DatePicker date = new DatePicker();
    public final ComboBox<LocalTime> start = new ComboBox<>();
    public final ComboBox<LocalTime> end = new ComboBox<>();
    public final Label freeHours = new Label();
    public final Label feeQuote = new Label();
    public final Button reserveButton = new Button("Reserve");

    public ReservationFormView() {
        super(10);
        start.getItems().addAll(ViewUtil.hours(6, 21));
        end.getItems().addAll(ViewUtil.hours(7, 22));
        start.setValue(LocalTime.of(9, 0));
        end.setValue(LocalTime.of(11, 0));
        driver.setPrefWidth(280);
        vehicle.setPrefWidth(280);
        space.setPrefWidth(280);
        for (Label l : new Label[]{policyInfo, freeHours, feeQuote}) {
            l.setWrapText(true);
            l.setMaxWidth(560);
            l.getStyleClass().add("hint");
        }
        feeQuote.getStyleClass().add("fee");
        reserveButton.getStyleClass().add("primary");
        reserveButton.setDefaultButton(true);

        GridPane form = ViewUtil.form();
        form.addRow(0, new Label("Driver"), driver);
        form.add(policyInfo, 1, 1);
        form.addRow(2, new Label("Vehicle"), vehicle);
        form.addRow(3, new Label("Space"), space);
        form.addRow(4, new Label("Date"), date);
        form.addRow(5, new Label("From"), start);
        form.addRow(6, new Label("To"), end);
        form.add(freeHours, 1, 7);
        form.add(feeQuote, 1, 8);
        form.add(reserveButton, 1, 9);

        getChildren().add(ViewUtil.titled("Request a reservation", form));
        setStyle("-fx-padding: 10;");
    }
}
