package edu.campus.parking.view;

import edu.campus.parking.model.Driver;
import edu.campus.parking.model.DriverCategory;
import edu.campus.parking.model.VehicleType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/** View: registered drivers with their vehicles, plus registration forms. */
public final class DriversView extends BorderPane {
    public final TableView<Driver> table = new TableView<>();
    public final TextField name = new TextField();
    public final ComboBox<DriverCategory> category = new ComboBox<>();
    public final CheckBox permit = new CheckBox("Accessibility permit");
    public final Button registerButton = new Button("Register driver");

    public final ComboBox<Driver> owner = new ComboBox<>();
    public final TextField plate = new TextField();
    public final ComboBox<VehicleType> vehicleType = new ComboBox<>();
    public final Button addVehicleButton = new Button("Register vehicle");

    public DriversView() {
        table.getColumns().add(ViewUtil.column("ID", Driver::getId, 60));
        table.getColumns().add(ViewUtil.column("Name", Driver::getName, 170));
        table.getColumns().add(ViewUtil.column("Category", Driver::getCategory, 90));
        table.getColumns().add(ViewUtil.column("Permit", d -> d.hasAccessibilityPermit() ? "Yes" : "No", 60));
        table.getColumns().add(ViewUtil.column("Vehicles", Driver::getVehicleList, 260));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        name.setPromptText("Full name");
        category.getItems().addAll(DriverCategory.values());
        category.getSelectionModel().selectFirst();
        HBox driverForm = new HBox(10, new Label("Name:"), name, new Label("Category:"), category, permit, registerButton);
        driverForm.getStyleClass().add("toolbar");

        plate.setPromptText("Plate, e.g. QRS-101");
        owner.setPrefWidth(230);
        vehicleType.getItems().addAll(VehicleType.values());
        vehicleType.getSelectionModel().selectFirst();
        HBox vehicleForm = new HBox(10, new Label("Driver:"), owner, new Label("Plate:"), plate, new Label("Type:"),
                vehicleType, addVehicleButton);
        vehicleForm.getStyleClass().add("toolbar");

        setTop(new VBox(8, ViewUtil.titled("Register a driver", driverForm),
                ViewUtil.titled("Register a vehicle", vehicleForm)));
        setCenter(table);
        setStyle("-fx-padding: 10;");
        BorderPane.setMargin(table, new javafx.geometry.Insets(8, 0, 0, 0));
    }
}
