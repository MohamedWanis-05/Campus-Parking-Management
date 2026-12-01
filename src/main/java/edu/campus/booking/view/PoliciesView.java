package edu.campus.booking.view;

import edu.campus.booking.model.UserCategory;
import edu.campus.booking.policy.BookingPolicy;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.util.EnumMap;
import java.util.Map;

/** View: choose which booking policy (strategy) applies to each user category. */
public final class PoliciesView extends VBox {
    public final Map<UserCategory, ComboBox<BookingPolicy>> selectors = new EnumMap<>(UserCategory.class);
    public final Map<UserCategory, Label> descriptions = new EnumMap<>(UserCategory.class);
    public final VBox catalog = new VBox(6);

    public PoliciesView() {
        super(10);
        GridPane grid = ViewUtil.form();
        int row = 0;
        for (UserCategory category : UserCategory.values()) {
            ComboBox<BookingPolicy> box = new ComboBox<>();
            box.setPrefWidth(200);
            Label description = new Label();
            description.setWrapText(true);
            description.getStyleClass().add("hint");
            description.setMaxWidth(560);
            selectors.put(category, box);
            descriptions.put(category, description);
            grid.addRow(row++, new Label(category + " policy"), box);
            grid.add(description, 1, row++);
        }
        getChildren().addAll(
                ViewUtil.titled("Active booking policies (switch at runtime)", grid),
                ViewUtil.titled("Available policies", catalog));
        setStyle("-fx-padding: 10;");
    }
}
