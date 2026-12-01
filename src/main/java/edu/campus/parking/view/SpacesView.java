package edu.campus.parking.view;

import edu.campus.parking.model.ParkingSpace;
import edu.campus.parking.model.SpaceCategory;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalTime;

/** View: browse spaces, check availability for a period, see free hours, add a space. No logic. */
public final class SpacesView extends BorderPane {
    public final ComboBox<Option<String>> zoneFilter = new ComboBox<>();
    public final ComboBox<Option<SpaceCategory>> categoryFilter = new ComboBox<>();
    public final TableView<ParkingSpace> table = new TableView<>();

    public final DatePicker periodDate = new DatePicker();
    public final ComboBox<LocalTime> periodStart = new ComboBox<>();
    public final ComboBox<LocalTime> periodEnd = new ComboBox<>();
    public final Button checkButton = new Button("Show available spaces");
    public final TextArea capacity = new TextArea();
    public final Label freeHoursTitle = new Label("Select a space to see its free hours on the chosen date");
    public final ListView<String> freeHours = new ListView<>();

    public final TextField newId = new TextField();
    public final ComboBox<String> newZone = new ComboBox<>();
    public final ComboBox<SpaceCategory> newCategory = new ComboBox<>();
    public final ComboBox<LocalTime> newOpening = new ComboBox<>();
    public final ComboBox<LocalTime> newClosing = new ComboBox<>();
    public final Button addButton = new Button("Add space");

    public SpacesView() {
        categoryFilter.getItems().add(new Option<>("All categories", null));
        for (SpaceCategory c : SpaceCategory.values()) {
            categoryFilter.getItems().add(new Option<>(c.toString(), c));
        }
        categoryFilter.getSelectionModel().selectFirst();
        zoneFilter.setPrefWidth(190);

        table.getColumns().add(ViewUtil.column("Space", ParkingSpace::getId, 70));
        table.getColumns().add(ViewUtil.column("Zone", ParkingSpace::getZone, 170));
        table.getColumns().add(ViewUtil.column("Category", ParkingSpace::getCategory, 120));
        table.getColumns().add(ViewUtil.column("Reservable hours", ParkingSpace::getOpeningHours, 120));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("No spaces match the filter"));

        HBox filters = new HBox(10, new Label("Zone:"), zoneFilter, new Label("Category:"), categoryFilter);
        filters.getStyleClass().add("toolbar");
        HBox period = new HBox(8, new Label("Period:"), periodDate, periodStart, new Label("to"), periodEnd, checkButton);
        period.getStyleClass().add("toolbar");
        periodStart.getItems().addAll(ViewUtil.hours(6, 21));
        periodEnd.getItems().addAll(ViewUtil.hours(7, 22));
        periodStart.setValue(LocalTime.of(10, 0));
        periodEnd.setValue(LocalTime.of(11, 0));
        periodDate.setPrefWidth(130);

        VBox center = new VBox(8, filters, period, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        center.setStyle("-fx-padding: 10;");

        capacity.setEditable(false);
        capacity.setPrefRowCount(4);
        capacity.setMinHeight(100);
        capacity.getStyleClass().add("mono");
        freeHoursTitle.setWrapText(true);
        VBox side = ViewUtil.titled("Capacity for the period", capacity, freeHoursTitle, freeHours);
        VBox.setVgrow(freeHours, Priority.ALWAYS);
        side.setPrefWidth(330);

        newZone.setEditable(true);
        newZone.setPromptText("zone");
        newCategory.getItems().addAll(SpaceCategory.values());
        newCategory.getSelectionModel().selectFirst();
        newOpening.getItems().addAll(ViewUtil.hours(0, 22));
        newClosing.getItems().addAll(ViewUtil.hours(1, 23));
        newOpening.setValue(LocalTime.of(6, 0));
        newClosing.setValue(LocalTime.of(22, 0));
        newId.setPromptText("e.g. B-03");

        GridPane form = ViewUtil.form();
        form.addRow(0, new Label("Space ID"), newId, new Label("Zone"), newZone, new Label("Category"), newCategory);
        form.addRow(1, new Label("From"), newOpening, new Label("To"), newClosing, new Label(""), addButton);

        setCenter(center);
        setRight(side);
        setBottom(ViewUtil.titled("Create a parking space", form));
    }
}
