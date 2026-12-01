package edu.campus.booking.view;

import edu.campus.booking.model.User;
import edu.campus.booking.model.UserCategory;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

/** View: registered users and a registration form. */
public final class UsersView extends BorderPane {
    public final TableView<User> table = new TableView<>();
    public final TextField name = new TextField();
    public final ComboBox<UserCategory> category = new ComboBox<>();
    public final Button registerButton = new Button("Register user");

    public UsersView() {
        table.getColumns().add(ViewUtil.column("ID", User::getId, 80));
        table.getColumns().add(ViewUtil.column("Name", User::getName, 220));
        table.getColumns().add(ViewUtil.column("Category", User::getCategory, 120));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        name.setPromptText("Full name");
        category.getItems().addAll(UserCategory.values());
        category.getSelectionModel().selectFirst();
        HBox form = new HBox(10, new Label("Name:"), name, new Label("Category:"), category, registerButton);
        form.getStyleClass().add("toolbar");

        setTop(ViewUtil.titled("Register a user", form));
        setCenter(table);
        setStyle("-fx-padding: 10;");
    }
}
