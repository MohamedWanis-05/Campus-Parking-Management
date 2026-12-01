package edu.campus.parking.view;

import edu.campus.parking.model.DriverCategory;
import edu.campus.parking.policy.ParkingPolicy;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.util.EnumMap;
import java.util.Map;

/** View: choose which allocation/fee policy (strategy) applies to each driver category. */
public final class PoliciesView extends VBox {
    public final Map<DriverCategory, ComboBox<ParkingPolicy>> selectors = new EnumMap<>(DriverCategory.class);
    public final Map<DriverCategory, Label> descriptions = new EnumMap<>(DriverCategory.class);
    public final VBox catalog = new VBox(6);

    public PoliciesView() {
        super(10);
        GridPane grid = ViewUtil.form();
        int row = 0;
        for (DriverCategory category : DriverCategory.values()) {
            ComboBox<ParkingPolicy> box = new ComboBox<>();
            box.setPrefWidth(180);
            Label description = new Label();
            description.setWrapText(true);
            description.setMaxWidth(600);
            description.getStyleClass().add("hint");
            selectors.put(category, box);
            descriptions.put(category, description);
            grid.addRow(row++, new Label(category + " drivers"), box);
            grid.add(description, 1, row++);
        }
        getChildren().addAll(
                ViewUtil.titled("Active parking policies (switch at runtime)", grid),
                ViewUtil.titled("Available policies", catalog));
        setStyle("-fx-padding: 10;");
    }
}
