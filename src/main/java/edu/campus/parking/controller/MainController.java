package edu.campus.parking.controller;

import edu.campus.parking.event.ParkingEvent;
import edu.campus.parking.event.ParkingListener;
import edu.campus.parking.facade.CampusParkingFacade;
import edu.campus.parking.model.Driver;
import edu.campus.parking.model.DriverCategory;
import edu.campus.parking.model.ParkingException;
import edu.campus.parking.model.ParkingSpace;
import edu.campus.parking.model.Reservation;
import edu.campus.parking.model.SpaceCategory;
import edu.campus.parking.model.TimeSlot;
import edu.campus.parking.model.Vehicle;
import edu.campus.parking.policy.ParkingPolicy;
import edu.campus.parking.view.ActivityView;
import edu.campus.parking.view.DriversView;
import edu.campus.parking.view.MainView;
import edu.campus.parking.view.Option;
import edu.campus.parking.view.PoliciesView;
import edu.campus.parking.view.ReservationFormView;
import edu.campus.parking.view.ReservationsView;
import edu.campus.parking.view.SpacesView;
import javafx.application.Platform;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * MVC <b>Controller</b>. Turns user gestures from the {@link MainView} into calls on the
 * {@link CampusParkingFacade} (the model's single entry point) and refreshes the view.
 * It is also an Observer of parking events, so every tab is refreshed whenever the model changes.
 */
public final class MainController implements ParkingListener {
    private final CampusParkingFacade model;
    private final MainView view;

    public MainController(CampusParkingFacade model, MainView view) {
        this.model = Objects.requireNonNull(model);
        this.view = Objects.requireNonNull(view);
    }

    public void initialize() {
        LocalDate tomorrow = model.today().plusDays(1);
        view.spaces.periodDate.setValue(tomorrow);
        view.reservationForm.date.setValue(tomorrow);

        bindSpacesTab(view.spaces);
        bindReservationForm(view.reservationForm);
        bindReservationsTab(view.reservations);
        bindDriversTab(view.drivers);
        bindPoliciesTab(view.policies);
        view.activity.inboxDriver.setOnAction(e -> refreshActivity());

        model.addParkingListener(this);
        refreshAll();
        view.showInfo("Loaded " + model.getSpaces().size() + " spaces in " + model.getZones().size() + " zones and "
                + model.getDrivers().size() + " drivers.");
    }

    /** Observer callback: the model changed, so refresh what is shown. */
    @Override
    public void onParkingEvent(ParkingEvent event) {
        if (Platform.isFxApplicationThread()) {
            refreshAll();
        } else {
            Platform.runLater(this::refreshAll);
        }
    }

    // ------------------------------------------------------------------ Spaces tab

    private void bindSpacesTab(SpacesView v) {
        v.zoneFilter.setOnAction(e -> refreshSpaceTable());
        v.categoryFilter.setOnAction(e -> refreshSpaceTable());
        v.checkButton.setOnAction(e -> handle(() -> {
            List<ParkingSpace> free = availableForPeriod();
            v.table.getItems().setAll(free);
            return free.size() + " space(s) available " + v.periodDate.getValue() + " " + v.periodStart.getValue()
                    + "-" + v.periodEnd.getValue() + " (table filtered; change a filter to show all).";
        }, false));
        v.table.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> refreshFreeHours());
        v.periodDate.setOnAction(e -> { refreshFreeHours(); refreshCapacity(); });
        v.periodStart.setOnAction(e -> refreshCapacity());
        v.periodEnd.setOnAction(e -> refreshCapacity());
        v.addButton.setOnAction(e -> handle(() -> {
            ParkingSpace s = model.addSpace(v.newId.getText(), v.newZone.getEditor().getText(), v.newCategory.getValue(),
                    v.newOpening.getValue(), v.newClosing.getValue());
            v.newId.clear();
            return "Space " + s + " created, reservable " + s.getOpeningHours() + ".";
        }, true));
    }

    private List<ParkingSpace> availableForPeriod() {
        SpacesView v = view.spaces;
        LocalDate date = required(v.periodDate.getValue(), "Choose a date.");
        LocalTime start = required(v.periodStart.getValue(), "Choose a start time.");
        LocalTime end = required(v.periodEnd.getValue(), "Choose an end time.");
        if (!end.isAfter(start)) {
            throw new ParkingException("End time must be after start time.");
        }
        return model.availableSpaces(date, start, end);
    }

    private void refreshSpaceTable() {
        SpacesView v = view.spaces;
        Option<String> zone = v.zoneFilter.getValue();
        Option<SpaceCategory> cat = v.categoryFilter.getValue();
        ParkingSpace selected = v.table.getSelectionModel().getSelectedItem();
        v.table.getItems().setAll(model.searchSpaces(zone == null ? null : zone.getValue(),
                cat == null ? null : cat.getValue()));
        if (selected != null && v.table.getItems().contains(selected)) {
            v.table.getSelectionModel().select(selected);
        }
    }

    private void refreshCapacity() {
        try {
            SpacesView v = view.spaces;
            availableForPeriod();
            v.capacity.setText(v.periodDate.getValue() + " " + v.periodStart.getValue() + "-" + v.periodEnd.getValue()
                    + System.lineSeparator() + model.capacitySummary(v.periodDate.getValue(), v.periodStart.getValue(),
                    v.periodEnd.getValue()));
        } catch (ParkingException e) {
            view.spaces.capacity.setText(e.getMessage());
        }
    }

    private void refreshFreeHours() {
        SpacesView v = view.spaces;
        ParkingSpace s = v.table.getSelectionModel().getSelectedItem();
        LocalDate date = v.periodDate.getValue();
        if (s == null || date == null) {
            v.freeHours.getItems().clear();
            v.freeHoursTitle.setText("Select a space to see its free hours on the chosen date");
            return;
        }
        List<TimeSlot> free = model.freeSlots(s.getId(), date);
        v.freeHoursTitle.setText("Free hours of " + s.getId() + " on " + date + ": " + free.size());
        v.freeHours.getItems().setAll(free.stream().map(t -> t.getStart() + " - " + t.getEnd())
                .collect(Collectors.toList()));
    }

    // ------------------------------------------------------------------ Reservation form

    private void bindReservationForm(ReservationFormView v) {
        v.driver.setOnAction(e -> { refreshVehicles(); refreshFormHints(); });
        v.vehicle.setOnAction(e -> refreshFormHints());
        v.space.setOnAction(e -> refreshFormHints());
        v.date.setOnAction(e -> refreshFormHints());
        v.end.setOnAction(e -> refreshFormHints());
        v.start.setOnAction(e -> {
            LocalTime start = v.start.getValue();
            if (start != null && (v.end.getValue() == null || !v.end.getValue().isAfter(start))) {
                v.end.setValue(start.plusHours(1));
            }
            refreshFormHints();
        });
        v.reserveButton.setOnAction(e -> handle(() -> {
            Driver d = required(v.driver.getValue(), "Choose a driver.");
            Vehicle veh = required(v.vehicle.getValue(), "Choose a vehicle (register one in 'Drivers & vehicles').");
            ParkingSpace s = required(v.space.getValue(), "Choose a parking space.");
            LocalDate date = required(v.date.getValue(), "Choose a date.");
            LocalTime start = required(v.start.getValue(), "Choose a start time.");
            LocalTime end = required(v.end.getValue(), "Choose an end time.");
            if (!end.isAfter(start)) {
                throw new ParkingException("End time must be after start time.");
            }
            Reservation r = model.reserve(d.getId(), veh.getPlate(), s.getId(), date, start, end);
            return "Reserved " + r.getId() + ": space " + s.getId() + " " + r.getSlot() + " for " + veh.getPlate()
                    + ", fee " + r.getFee() + " EGP (" + r.getPolicyName() + " policy).";
        }, true));
    }

    private void refreshVehicles() {
        ReservationFormView v = view.reservationForm;
        Driver d = v.driver.getValue();
        keepSelection(v.vehicle, d == null ? List.of() : new ArrayList<>(d.getVehicles()), Vehicle::getPlate);
    }

    private void refreshFormHints() {
        ReservationFormView v = view.reservationForm;
        Driver d = v.driver.getValue();
        v.policyInfo.setText(d == null ? "" : "Policy: " + model.policyFor(d.getCategory()).getName() + " - "
                + model.policyFor(d.getCategory()).describe()
                + (d.hasAccessibilityPermit() ? " Has an accessibility permit." : ""));
        ParkingSpace s = v.space.getValue();
        if (s != null && v.date.getValue() != null) {
            List<TimeSlot> free = model.freeSlots(s.getId(), v.date.getValue());
            v.freeHours.setText(free.isEmpty() ? "No free hours on this day." : "Free hours: "
                    + free.stream().map(t -> t.getStart().toString()).collect(Collectors.joining("  ")));
        } else {
            v.freeHours.setText("");
        }
        LocalTime start = v.start.getValue();
        LocalTime end = v.end.getValue();
        if (d != null && s != null && v.date.getValue() != null && start != null && end != null && end.isAfter(start)) {
            v.feeQuote.setText("Fee under the current policy: "
                    + model.quoteFee(d.getId(), s.getId(), v.date.getValue(), start, end) + " EGP");
        } else {
            v.feeQuote.setText("");
        }
    }

    // ------------------------------------------------------------------ Reservations tab

    private void bindReservationsTab(ReservationsView v) {
        v.driverFilter.setOnAction(e -> refreshReservationsTable());
        v.checkInButton.setOnAction(e -> onSelected(id -> { model.checkIn(id); return "Vehicle checked in for " + id + "."; }));
        v.completeButton.setOnAction(e -> onSelected(id -> { model.complete(id); return "Completed " + id + ", space released."; }));
        v.cancelButton.setOnAction(e -> onSelected(id -> { model.cancel(id); return "Cancelled " + id + ", space released."; }));
        v.undoButton.setOnAction(e -> handle(model::undoLast, true));
    }

    private void onSelected(Function<String, String> action) {
        Reservation selected = view.reservations.table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            view.showError("Select a reservation in the table first.");
            return;
        }
        handle(() -> action.apply(selected.getId()), true);
    }

    private void refreshReservationsTable() {
        ReservationsView v = view.reservations;
        Option<Driver> filter = v.driverFilter.getValue();
        Reservation selected = v.table.getSelectionModel().getSelectedItem();
        List<Reservation> list = (filter == null || filter.getValue() == null)
                ? model.getReservations() : model.getReservationsOf(filter.getValue().getId());
        v.table.getItems().setAll(list);
        v.table.refresh();
        if (selected != null && list.contains(selected)) {
            v.table.getSelectionModel().select(selected);
        }
        v.history.getItems().setAll(model.commandHistory());
        v.undoButton.setDisable(!model.canUndo());
    }

    // ------------------------------------------------------------------ Drivers tab

    private void bindDriversTab(DriversView v) {
        v.registerButton.setOnAction(e -> handle(() -> {
            Driver d = model.registerDriver(v.name.getText(), v.category.getValue(), v.permit.isSelected());
            v.name.clear();
            v.permit.setSelected(false);
            v.owner.setValue(d);
            return "Registered " + d + ". Now register a vehicle for this driver.";
        }, true));
        v.addVehicleButton.setOnAction(e -> handle(() -> {
            Driver d = required(v.owner.getValue(), "Choose the vehicle's driver.");
            Vehicle veh = model.registerVehicle(d.getId(), v.plate.getText(), v.vehicleType.getValue());
            v.plate.clear();
            return "Registered vehicle " + veh + " for " + d.getName() + ".";
        }, true));
    }

    // ------------------------------------------------------------------ Policies tab

    private void bindPoliciesTab(PoliciesView v) {
        for (ParkingPolicy p : model.availablePolicies()) {
            Label l = new Label(p.getName() + ": " + p.describe());
            l.setWrapText(true);
            v.catalog.getChildren().add(l);
        }
        for (DriverCategory category : DriverCategory.values()) {
            ComboBox<ParkingPolicy> box = v.selectors.get(category);
            box.getItems().setAll(model.availablePolicies());
            box.setValue(model.policyFor(category));
            v.descriptions.get(category).setText(model.policyFor(category).describe());
            box.setOnAction(e -> {
                ParkingPolicy chosen = box.getValue();
                if (chosen != null && chosen != model.policyFor(category)) {
                    model.assignPolicy(category, chosen.getName());
                    v.descriptions.get(category).setText(chosen.describe());
                    refreshFormHints();
                    view.showInfo(category + " drivers now use the '" + chosen.getName() + "' policy.");
                }
            });
        }
    }

    // ------------------------------------------------------------------ Activity tab

    private void refreshActivity() {
        ActivityView v = view.activity;
        Driver d = v.inboxDriver.getValue();
        v.notifications.getItems().setAll(d == null ? List.of() : model.notificationsFor(d.getId()));
        v.auditLog.getItems().setAll(model.auditLog());
        v.auditLog.scrollTo(Math.max(0, v.auditLog.getItems().size() - 1));
        v.occupancy.setText(model.occupancySummary());
    }

    // ------------------------------------------------------------------ helpers

    private void refreshAll() {
        List<Driver> drivers = model.getDrivers();
        view.drivers.table.getItems().setAll(drivers);
        view.drivers.table.refresh();
        keepSelection(view.reservationForm.driver, drivers, Driver::getId);
        keepSelection(view.drivers.owner, drivers, Driver::getId);
        keepSelection(view.activity.inboxDriver, drivers, Driver::getId);
        keepSelection(view.reservationForm.space, model.getSpaces(), ParkingSpace::getId);
        refreshVehicles();

        List<Option<String>> zones = new ArrayList<>();
        zones.add(new Option<>("All zones", null));
        model.getZones().forEach(z -> zones.add(new Option<>(z, z)));
        keepOption(view.spaces.zoneFilter, zones);
        String typedZone = view.spaces.newZone.getEditor().getText();
        view.spaces.newZone.getItems().setAll(model.getZones());
        view.spaces.newZone.getEditor().setText(typedZone);

        List<Option<Driver>> filters = new ArrayList<>();
        filters.add(new Option<>("All drivers", null));
        drivers.forEach(d -> filters.add(new Option<>(d.getName(), d)));
        keepOption(view.reservations.driverFilter, filters);

        refreshSpaceTable();
        refreshFreeHours();
        refreshCapacity();
        refreshFormHints();
        refreshReservationsTable();
        refreshActivity();
    }

    /** Replaces the items of a combo box and keeps the previously selected entity (by id). */
    private static <T> void keepSelection(ComboBox<T> box, List<T> items, Function<T, String> id) {
        T old = box.getValue();
        box.getItems().setAll(items);
        T match = old == null ? null
                : items.stream().filter(i -> id.apply(i).equals(id.apply(old))).findFirst().orElse(null);
        box.setValue(match != null ? match : (items.isEmpty() ? null : items.get(0)));
    }

    /** Same as keepSelection for "All / value" option lists, compared by label. */
    private static <T> void keepOption(ComboBox<Option<T>> box, List<Option<T>> items) {
        String old = box.getValue() == null ? null : box.getValue().toString();
        box.getItems().setAll(items);
        box.setValue(items.stream().filter(o -> o.toString().equals(old)).findFirst().orElse(items.get(0)));
    }

    private static <T> T required(T value, String message) {
        if (value == null) {
            throw new ParkingException(message);
        }
        return value;
    }

    /** Runs an action and shows its outcome (or the violated rule) in the status bar. */
    private void handle(Supplier<String> action, boolean refresh) {
        try {
            view.showInfo(action.get());
        } catch (ParkingException | IllegalArgumentException e) {
            view.showError(e.getMessage());
        } finally {
            if (refresh) {
                refreshAll();
            }
        }
    }
}
