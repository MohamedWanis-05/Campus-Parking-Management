package edu.campus.parking.view;

import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** MVC <b>View</b>: the main window. It only lays out controls; the controller wires behaviour. */
public final class MainView extends BorderPane {
    public final SpacesView spaces = new SpacesView();
    public final ReservationFormView reservationForm = new ReservationFormView();
    public final ReservationsView reservations = new ReservationsView();
    public final DriversView drivers = new DriversView();
    public final PoliciesView policies = new PoliciesView();
    public final ActivityView activity = new ActivityView();
    public final TabPane tabs = new TabPane();
    private final Label status = new Label("Ready");

    public MainView() {
        Label title = new Label("Campus Parking Management");
        title.getStyleClass().add("app-title");
        Label subtitle = new Label("Parking spaces, permits and reservations");
        subtitle.getStyleClass().add("app-subtitle");
        VBox header = new VBox(2, title, subtitle);
        header.getStyleClass().add("header");

        tabs.getTabs().addAll(
                tab("Spaces", spaces),
                tab("New reservation", reservationForm),
                tab("Reservations", reservations),
                tab("Drivers & vehicles", drivers),
                tab("Policies", policies),
                tab("Activity", activity));

        HBox statusBar = new HBox(status);
        statusBar.getStyleClass().add("status-bar");

        setTop(header);
        setCenter(tabs);
        setBottom(statusBar);
    }

    private static Tab tab(String name, Node content) {
        Tab tab = new Tab(name, content);
        tab.setClosable(false);
        return tab;
    }

    public void showInfo(String message) {
        status.setText(message);
        status.getStyleClass().setAll("label", "status-ok");
    }

    public void showError(String message) {
        status.setText(message);
        status.getStyleClass().setAll("label", "status-error");
    }
}
