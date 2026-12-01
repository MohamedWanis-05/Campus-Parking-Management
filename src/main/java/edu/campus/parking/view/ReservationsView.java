package edu.campus.parking.view;

import edu.campus.parking.model.Driver;
import edu.campus.parking.model.Reservation;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** View: list reservations and change their status; shows the command history. */
public final class ReservationsView extends BorderPane {
    public final ComboBox<Option<Driver>> driverFilter = new ComboBox<>();
    public final TableView<Reservation> table = new TableView<>();
    public final Button checkInButton = new Button("Vehicle arrived");
    public final Button completeButton = new Button("Vehicle left (complete)");
    public final Button cancelButton = new Button("Cancel");
    public final Button undoButton = new Button("Undo last action");
    public final ListView<String> history = new ListView<>();

    public ReservationsView() {
        table.getColumns().add(ViewUtil.column("ID", Reservation::getId, 60));
        table.getColumns().add(ViewUtil.column("Driver", r -> r.getDriver().getName(), 120));
        table.getColumns().add(ViewUtil.column("Vehicle", r -> r.getVehicle().getPlate(), 80));
        table.getColumns().add(ViewUtil.column("Space", r -> r.getSpace().getId(), 55));
        table.getColumns().add(ViewUtil.column("Date", r -> r.getSlot().getDate(), 90));
        table.getColumns().add(ViewUtil.column("Time", r -> r.getSlot().getStart() + "-" + r.getSlot().getEnd(), 90));
        table.getColumns().add(ViewUtil.column("Fee (EGP)", Reservation::getFee, 70));
        table.getColumns().add(ViewUtil.column("Policy", Reservation::getPolicyName, 75));
        table.getColumns().add(ViewUtil.column("Status", Reservation::getStatus, 90));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No reservations yet"));

        cancelButton.getStyleClass().add("danger");
        HBox toolbar = new HBox(8, new Label("Show:"), driverFilter, checkInButton, completeButton, cancelButton,
                undoButton);
        toolbar.getStyleClass().add("toolbar");

        VBox center = new VBox(8, toolbar, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        center.setStyle("-fx-padding: 10;");

        VBox historyBox = ViewUtil.titled("Command history", history);
        VBox.setVgrow(history, Priority.ALWAYS);
        historyBox.setPrefWidth(250);

        setCenter(center);
        setRight(historyBox);
    }
}
