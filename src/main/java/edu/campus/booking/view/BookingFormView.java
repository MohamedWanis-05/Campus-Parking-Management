package edu.campus.booking.view;

import edu.campus.booking.model.Facility;
import edu.campus.booking.model.User;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.time.LocalTime;

/** View: form for creating a new booking. */
public final class BookingFormView extends VBox {
    public final ComboBox<User> user = new ComboBox<>();
    public final Label policyInfo = new Label();
    public final ComboBox<Facility> facility = new ComboBox<>();
    public final Label facilityInfo = new Label();
    public final DatePicker date = new DatePicker();
    public final ComboBox<LocalTime> start = new ComboBox<>();
    public final ComboBox<LocalTime> end = new ComboBox<>();
    public final Spinner<Integer> attendees = new Spinner<>(1, 500, 1);
    public final Label freeSlots = new Label();
    public final Button bookButton = new Button("Book");

    public BookingFormView() {
        super(10);
        start.getItems().addAll(ViewUtil.hours(6, 22));
        end.getItems().addAll(ViewUtil.hours(7, 23));
        start.setValue(LocalTime.of(10, 0));
        end.setValue(LocalTime.of(11, 0));
        attendees.setEditable(true);
        user.setPrefWidth(260);
        facility.setPrefWidth(260);
        policyInfo.setWrapText(true);
        policyInfo.getStyleClass().add("hint");
        facilityInfo.getStyleClass().add("hint");
        freeSlots.setWrapText(true);
        freeSlots.getStyleClass().add("hint");
        bookButton.getStyleClass().add("primary");
        bookButton.setDefaultButton(true);

        GridPane form = ViewUtil.form();
        form.addRow(0, new Label("User"), user);
        form.add(policyInfo, 1, 1);
        form.addRow(2, new Label("Facility"), facility);
        form.add(facilityInfo, 1, 3);
        form.addRow(4, new Label("Date"), date);
        form.addRow(5, new Label("From"), start);
        form.addRow(6, new Label("To"), end);
        form.add(freeSlots, 1, 7);
        form.addRow(8, new Label("Attendees"), attendees);
        form.add(bookButton, 1, 9);
        policyInfo.setMaxWidth(520);
        freeSlots.setMaxWidth(520);

        getChildren().add(ViewUtil.titled("New booking", form));
        setStyle("-fx-padding: 10;");
    }
}
