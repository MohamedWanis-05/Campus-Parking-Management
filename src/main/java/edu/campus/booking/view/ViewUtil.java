package edu.campus.booking.view;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/** Small helpers shared by the view classes. */
final class ViewUtil {
    private ViewUtil() { }

    static <S> TableColumn<S, String> column(String title, Function<S, Object> getter, double width) {
        TableColumn<S, String> c = new TableColumn<>(title);
        c.setCellValueFactory(cell -> new ReadOnlyStringWrapper(String.valueOf(getter.apply(cell.getValue()))));
        c.setPrefWidth(width);
        return c;
    }

    static <S> TableColumn<S, Integer> intColumn(String title, Function<S, Integer> getter, double width) {
        TableColumn<S, Integer> c = new TableColumn<>(title);
        c.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(getter.apply(cell.getValue())));
        c.setPrefWidth(width);
        return c;
    }

    static GridPane form() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(8);
        grid.setPadding(new Insets(10));
        return grid;
    }

    static VBox titled(String title, javafx.scene.Node... content) {
        Label label = new Label(title);
        label.getStyleClass().add("section-title");
        VBox box = new VBox(6);
        box.getChildren().add(label);
        box.getChildren().addAll(content);
        box.setPadding(new Insets(10));
        box.getStyleClass().add("card");
        return box;
    }

    static List<LocalTime> hours(int from, int to) {
        List<LocalTime> list = new ArrayList<>();
        for (int h = from; h <= to; h++) {
            list.add(LocalTime.of(h, 0));
        }
        return list;
    }
}
