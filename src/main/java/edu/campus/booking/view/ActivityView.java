package edu.campus.booking.view;

import edu.campus.booking.model.User;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ListView;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/** View: output of the three independent observers (notifications, audit log, occupancy). */
public final class ActivityView extends SplitPane {
    public final ComboBox<User> inboxUser = new ComboBox<>();
    public final ListView<String> notifications = new ListView<>();
    public final ListView<String> auditLog = new ListView<>();
    public final TextArea occupancy = new TextArea();

    public ActivityView() {
        occupancy.setEditable(false);
        occupancy.setStyle("-fx-font-family: 'monospace';");
        inboxUser.setPrefWidth(240);

        VBox inbox = ViewUtil.titled("User notifications", new HBox(8, inboxUser), notifications);
        VBox.setVgrow(notifications, Priority.ALWAYS);
        VBox audit = ViewUtil.titled("Audit log", auditLog);
        VBox.setVgrow(auditLog, Priority.ALWAYS);
        VBox occ = ViewUtil.titled("Occupancy monitor", occupancy);
        VBox.setVgrow(occupancy, Priority.ALWAYS);

        SplitPane left = new SplitPane(inbox, occ);
        left.setOrientation(javafx.geometry.Orientation.VERTICAL);
        getItems().addAll(left, audit);
        setDividerPositions(0.42);
    }
}
