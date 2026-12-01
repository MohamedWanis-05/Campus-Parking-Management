package edu.campus.parking.view;

import edu.campus.parking.model.Driver;
import javafx.geometry.Orientation;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** View: output of the three independent observers (notifications, audit log, occupancy). */
public final class ActivityView extends SplitPane {
    public final ComboBox<Driver> inboxDriver = new ComboBox<>();
    public final ListView<String> notifications = new ListView<>();
    public final ListView<String> auditLog = new ListView<>();
    public final TextArea occupancy = new TextArea();

    public ActivityView() {
        occupancy.setEditable(false);
        occupancy.getStyleClass().add("mono");
        inboxDriver.setPrefWidth(240);

        VBox inbox = ViewUtil.titled("Driver notifications", new HBox(8, inboxDriver), notifications);
        VBox.setVgrow(notifications, Priority.ALWAYS);
        VBox occ = ViewUtil.titled("Occupancy monitor", occupancy);
        VBox.setVgrow(occupancy, Priority.ALWAYS);
        VBox audit = ViewUtil.titled("Audit log", auditLog);
        VBox.setVgrow(auditLog, Priority.ALWAYS);

        SplitPane left = new SplitPane(inbox, occ);
        left.setOrientation(Orientation.VERTICAL);
        getItems().addAll(left, audit);
        setDividerPositions(0.55);
    }
}
