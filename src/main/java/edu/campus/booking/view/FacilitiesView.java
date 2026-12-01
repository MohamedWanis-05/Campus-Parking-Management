package edu.campus.booking.view;

import edu.campus.booking.model.Facility;
import edu.campus.booking.model.FacilityType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.LocalTime;

/** View: browse/search facilities, see free slots, add a facility. Contains no logic. */
public final class FacilitiesView extends BorderPane {
    public final ComboBox<Option<FacilityType>> typeFilter = new ComboBox<>();
    public final Spinner<Integer> minCapacity = new Spinner<>(1, 100, 1);
    public final Button searchButton = new Button("Search");
    public final TableView<Facility> table = new TableView<>();
    public final DatePicker slotDate = new DatePicker();
    public final ListView<String> freeSlots = new ListView<>();
    public final Label freeSlotsTitle = new Label("Select a facility to see its free slots");

    public final TextField newId = new TextField();
    public final TextField newName = new TextField();
    public final ComboBox<FacilityType> newType = new ComboBox<>();
    public final Spinner<Integer> newCapacity = new Spinner<>(1, 500, 6);
    public final ComboBox<LocalTime> newOpening = new ComboBox<>();
    public final ComboBox<LocalTime> newClosing = new ComboBox<>();
    public final Button addButton = new Button("Add facility");

    public FacilitiesView() {
        typeFilter.getItems().add(new Option<>("All types", null));
        for (FacilityType t : FacilityType.values()) {
            typeFilter.getItems().add(new Option<>(t.toString(), t));
        }
        typeFilter.getSelectionModel().selectFirst();
        minCapacity.setEditable(true);
        minCapacity.setPrefWidth(80);

        table.getColumns().add(ViewUtil.column("ID", Facility::getId, 80));
        table.getColumns().add(ViewUtil.column("Name", Facility::getName, 160));
        table.getColumns().add(ViewUtil.column("Type", Facility::getType, 120));
        table.getColumns().add(ViewUtil.intColumn("Capacity", Facility::getCapacity, 80));
        table.getColumns().add(ViewUtil.column("Opening hours", Facility::getOpeningHours, 120));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        HBox filters = new HBox(10, new Label("Type:"), typeFilter, new Label("Min capacity:"), minCapacity, searchButton);
        filters.getStyleClass().add("toolbar");

        freeSlotsTitle.setWrapText(true);
        VBox slotsBox = ViewUtil.titled("Free time slots", new HBox(8, new Label("Date:"), slotDate),
                freeSlotsTitle, freeSlots);
        VBox.setVgrow(freeSlots, Priority.ALWAYS);
        slotsBox.setPrefWidth(280);

        newType.getItems().addAll(FacilityType.values());
        newType.getSelectionModel().selectFirst();
        newOpening.getItems().addAll(ViewUtil.hours(6, 23));
        newClosing.getItems().addAll(ViewUtil.hours(7, 23));
        newOpening.setValue(LocalTime.of(8, 0));
        newClosing.setValue(LocalTime.of(20, 0));
        newCapacity.setEditable(true);
        newId.setPromptText("e.g. SR-103");
        newName.setPromptText("e.g. Study Room C");

        GridPane form = ViewUtil.form();
        form.addRow(0, new Label("ID"), newId, new Label("Name"), newName, new Label("Type"), newType);
        form.addRow(1, new Label("Capacity"), newCapacity, new Label("Opens"), newOpening, new Label("Closes"), newClosing);
        form.add(addButton, 5, 2);
        VBox addBox = ViewUtil.titled("Create a facility", form);

        VBox center = new VBox(8, filters, table);
        VBox.setVgrow(table, Priority.ALWAYS);
        center.setStyle("-fx-padding: 10;");
        setCenter(center);
        setRight(slotsBox);
        setBottom(addBox);
    }
}
