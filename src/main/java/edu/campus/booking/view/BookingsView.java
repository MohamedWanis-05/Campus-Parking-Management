package edu.campus.booking.view;

import edu.campus.booking.model.Booking;
import edu.campus.booking.model.User;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** View: list bookings and change their status; shows the command history. */
public final class BookingsView extends BorderPane {
    public final ComboBox<Option<User>> userFilter = new ComboBox<>();
    public final TableView<Booking> table = new TableView<>();
    public final Button checkInButton = new Button("Check in");
    public final Button completeButton = new Button("Complete");
    public final Button cancelButton = new Button("Cancel booking");
    public final Button undoButton = new Button("Undo last action");
    public final ListView<String> history = new ListView<>();

    public BookingsView() {
        table.getColumns().add(ViewUtil.column("ID", Booking::getId, 70));
        table.getColumns().add(ViewUtil.column("User", b -> b.getUser().getName(), 130));
        table.getColumns().add(ViewUtil.column("Facility", b -> b.getFacility().getName(), 140));
        table.getColumns().add(ViewUtil.column("Date", b -> b.getSlot().getDate(), 95));
        table.getColumns().add(ViewUtil.column("Time", b -> b.getSlot().getStart() + " - " + b.getSlot().getEnd(), 100));
        table.getColumns().add(ViewUtil.intColumn("People", Booking::getAttendees, 60));
        table.getColumns().add(ViewUtil.column("Status", Booking::getStatus, 100));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No bookings yet"));

        cancelButton.getStyleClass().add("danger");
        HBox toolbar = new HBox(10, new Label("Show:"), userFilter, checkInButton, completeButton, cancelButton, undoButton);
        toolbar.getStyleClass().add("toolbar");

        VBox center = new VBox(8, toolbar, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        center.setStyle("-fx-padding: 10;");

        VBox historyBox = ViewUtil.titled("Command history", history);
        VBox.setVgrow(history, Priority.ALWAYS);
        historyBox.setPrefWidth(280);

        setCenter(center);
        setRight(historyBox);
    }
}
