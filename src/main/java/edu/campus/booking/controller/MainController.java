package edu.campus.booking.controller;

import edu.campus.booking.event.BookingEvent;
import edu.campus.booking.event.BookingListener;
import edu.campus.booking.facade.CampusBookingFacade;
import edu.campus.booking.model.Booking;
import edu.campus.booking.model.BookingException;
import edu.campus.booking.model.Facility;
import edu.campus.booking.model.FacilityType;
import edu.campus.booking.model.TimeSlot;
import edu.campus.booking.model.User;
import edu.campus.booking.model.UserCategory;
import edu.campus.booking.policy.BookingPolicy;
import edu.campus.booking.view.ActivityView;
import edu.campus.booking.view.BookingFormView;
import edu.campus.booking.view.BookingsView;
import edu.campus.booking.view.FacilitiesView;
import edu.campus.booking.view.MainView;
import edu.campus.booking.view.Option;
import edu.campus.booking.view.PoliciesView;
import edu.campus.booking.view.UsersView;
import javafx.application.Platform;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * MVC <b>Controller</b>. Translates user gestures from the {@link MainView} into calls on the
 * {@link CampusBookingFacade} (the model's single entry point) and refreshes the view.
 * <p>
 * It also registers itself as an Observer of booking events, so every screen is refreshed
 * whenever the model changes, no matter which screen caused the change.
 */
public final class MainController implements BookingListener {
    private final CampusBookingFacade model;
    private final MainView view;

    public MainController(CampusBookingFacade model, MainView view) {
        this.model = Objects.requireNonNull(model);
        this.view = Objects.requireNonNull(view);
    }

    public void initialize() {
        LocalDate tomorrow = model.today().plusDays(1);
        view.facilities.slotDate.setValue(tomorrow);
        view.bookingForm.date.setValue(tomorrow);

        bindFacilitiesTab(view.facilities);
        bindBookingForm(view.bookingForm);
        bindBookingsTab(view.bookings);
        bindUsersTab(view.users);
        bindPoliciesTab(view.policies);
        bindActivityTab(view.activity);

        model.addBookingListener(this);
        refreshAll();
        view.showInfo("Loaded " + model.getFacilities().size() + " facilities and " + model.getUsers().size() + " users.");
    }

    /** Observer callback: the model changed, so refresh what is shown. */
    @Override
    public void onBookingEvent(BookingEvent event) {
        if (Platform.isFxApplicationThread()) {
            refreshAll();
        } else {
            Platform.runLater(this::refreshAll);
        }
    }

    // ------------------------------------------------------------------ Facilities tab

    private void bindFacilitiesTab(FacilitiesView v) {
        v.searchButton.setOnAction(e -> refreshFacilityTable());
        v.typeFilter.setOnAction(e -> refreshFacilityTable());
        v.table.getSelectionModel().selectedItemProperty().addListener((o, a, b) -> refreshFacilitySlots());
        v.slotDate.setOnAction(e -> refreshFacilitySlots());
        v.addButton.setOnAction(e -> handle(() -> {
            Facility f = model.addFacility(v.newId.getText(), v.newName.getText(), v.newType.getValue(),
                    v.newCapacity.getValue(), v.newOpening.getValue(), v.newClosing.getValue());
            v.newId.clear();
            v.newName.clear();
            refreshAll();
            return "Facility " + f + " created with " + f.dailySlots(model.today()).size() + " one-hour slots per day.";
        }));
    }

    private void refreshFacilityTable() {
        FacilitiesView v = view.facilities;
        Option<FacilityType> type = v.typeFilter.getValue();
        Facility selected = v.table.getSelectionModel().getSelectedItem();
        v.table.getItems().setAll(model.searchFacilities(type == null ? null : type.getValue(), v.minCapacity.getValue()));
        if (selected != null && v.table.getItems().contains(selected)) {
            v.table.getSelectionModel().select(selected);
        }
    }

    private void refreshFacilitySlots() {
        FacilitiesView v = view.facilities;
        Facility f = v.table.getSelectionModel().getSelectedItem();
        LocalDate date = v.slotDate.getValue();
        if (f == null || date == null) {
            v.freeSlots.getItems().clear();
            return;
        }
        List<TimeSlot> free = model.freeSlots(f.getId(), date);
        v.freeSlotsTitle.setText(f.getName() + " on " + date + ": " + free.size() + " free slot(s)");
        v.freeSlots.getItems().setAll(free.stream()
                .map(s -> s.getStart() + " - " + s.getEnd()).collect(Collectors.toList()));
    }

    // ------------------------------------------------------------------ Booking form

    private void bindBookingForm(BookingFormView v) {
        v.user.setOnAction(e -> refreshBookingHints());
        v.facility.setOnAction(e -> refreshBookingHints());
        v.date.setOnAction(e -> refreshBookingHints());
        v.start.setOnAction(e -> {
            LocalTime start = v.start.getValue();
            if (start != null && (v.end.getValue() == null || !v.end.getValue().isAfter(start))) {
                v.end.setValue(start.plusHours(1));
            }
        });
        v.bookButton.setOnAction(e -> handle(() -> {
            User user = required(v.user.getValue(), "Choose a user.");
            Facility facility = required(v.facility.getValue(), "Choose a facility.");
            LocalDate date = required(v.date.getValue(), "Choose a date.");
            LocalTime start = required(v.start.getValue(), "Choose a start time.");
            LocalTime end = required(v.end.getValue(), "Choose an end time.");
            if (!end.isAfter(start)) {
                throw new BookingException("End time must be after start time.");
            }
            Booking b = model.book(user.getId(), facility.getId(), date, start, end, v.attendees.getValue());
            return "Booked " + b.getId() + ": " + facility.getName() + " " + b.getSlot() + " for " + user.getName()
                    + " (" + model.policyFor(user.getCategory()).getName() + " policy).";
        }));
    }

    private void refreshBookingHints() {
        BookingFormView v = view.bookingForm;
        User user = v.user.getValue();
        v.policyInfo.setText(user == null ? "" : "Policy: " + model.policyFor(user.getCategory()).getName()
                + " - " + model.policyFor(user.getCategory()).describe());
        Facility f = v.facility.getValue();
        v.facilityInfo.setText(f == null ? "" : f.getType() + ", capacity " + f.getCapacity() + ", open " + f.getOpeningHours());
        if (f != null && v.date.getValue() != null) {
            List<TimeSlot> free = model.freeSlots(f.getId(), v.date.getValue());
            v.freeSlots.setText(free.isEmpty() ? "No free slots on this day."
                    : "Free hours: " + free.stream().map(s -> s.getStart().toString()).collect(Collectors.joining("  ")));
        } else {
            v.freeSlots.setText("");
        }
    }

    // ------------------------------------------------------------------ Bookings tab

    private void bindBookingsTab(BookingsView v) {
        v.userFilter.setOnAction(e -> refreshBookingsTable());
        v.checkInButton.setOnAction(e -> onSelectedBooking(id -> { model.checkIn(id); return "Checked in " + id + "."; }));
        v.completeButton.setOnAction(e -> onSelectedBooking(id -> { model.complete(id); return "Completed " + id + ", slot released."; }));
        v.cancelButton.setOnAction(e -> onSelectedBooking(id -> { model.cancel(id); return "Cancelled " + id + ", slot released."; }));
        v.undoButton.setOnAction(e -> handle(model::undoLast));
    }

    private void onSelectedBooking(Function<String, String> action) {
        Booking selected = view.bookings.table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            view.showError("Select a booking in the table first.");
            return;
        }
        handle(() -> action.apply(selected.getId()));
    }

    private void refreshBookingsTable() {
        BookingsView v = view.bookings;
        Option<User> filter = v.userFilter.getValue();
        Booking selected = v.table.getSelectionModel().getSelectedItem();
        List<Booking> list = (filter == null || filter.getValue() == null)
                ? model.getBookings() : model.getBookingsOf(filter.getValue().getId());
        v.table.getItems().setAll(list);
        v.table.refresh();
        if (selected != null && list.contains(selected)) {
            v.table.getSelectionModel().select(selected);
        }
        v.history.getItems().setAll(model.commandHistory());
        v.undoButton.setDisable(!model.canUndo());
    }

    // ------------------------------------------------------------------ Users tab

    private void bindUsersTab(UsersView v) {
        v.registerButton.setOnAction(e -> handle(() -> {
            User u = model.registerUser(v.name.getText(), v.category.getValue());
            v.name.clear();
            refreshAll();
            return "Registered " + u + ".";
        }));
    }

    // ------------------------------------------------------------------ Policies tab

    private void bindPoliciesTab(PoliciesView v) {
        v.catalog.getChildren().clear();
        for (BookingPolicy p : model.availablePolicies()) {
            Label l = new Label(p.getName() + ": " + p.describe());
            l.setWrapText(true);
            v.catalog.getChildren().add(l);
        }
        for (UserCategory category : UserCategory.values()) {
            ComboBox<BookingPolicy> box = v.selectors.get(category);
            box.getItems().setAll(model.availablePolicies());
            box.setValue(model.policyFor(category));
            v.descriptions.get(category).setText(model.policyFor(category).describe());
            box.setOnAction(e -> {
                BookingPolicy chosen = box.getValue();
                if (chosen != null && chosen != model.policyFor(category)) {
                    model.assignPolicy(category, chosen.getName());
                    v.descriptions.get(category).setText(chosen.describe());
                    refreshBookingHints();
                    view.showInfo(category + " bookings now use the '" + chosen.getName() + "' policy.");
                }
            });
        }
    }

    // ------------------------------------------------------------------ Activity tab

    private void bindActivityTab(ActivityView v) {
        v.inboxUser.setOnAction(e -> refreshActivity());
    }

    private void refreshActivity() {
        ActivityView v = view.activity;
        User u = v.inboxUser.getValue();
        v.notifications.getItems().setAll(u == null ? List.of() : model.notificationsFor(u.getId()));
        v.auditLog.getItems().setAll(model.auditLog());
        v.auditLog.scrollTo(Math.max(0, v.auditLog.getItems().size() - 1));
        v.occupancy.setText(model.occupancySummary());
    }

    // ------------------------------------------------------------------ helpers

    private void refreshAll() {
        List<User> users = model.getUsers();
        List<Facility> facilities = model.getFacilities();

        view.users.table.getItems().setAll(users);
        keepSelection(view.bookingForm.user, users, User::getId);
        keepSelection(view.activity.inboxUser, users, User::getId);
        keepSelection(view.bookingForm.facility, facilities, Facility::getId);

        Option<User> currentFilter = view.bookings.userFilter.getValue();
        view.bookings.userFilter.getItems().setAll(new Option<User>("All users", null));
        users.forEach(u -> view.bookings.userFilter.getItems().add(new Option<>(u.getName(), u)));
        String filterId = currentFilter == null || currentFilter.getValue() == null ? null : currentFilter.getValue().getId();
        view.bookings.userFilter.getItems().stream()
                .filter(o -> filterId == null ? o.getValue() == null : o.getValue() != null && o.getValue().getId().equals(filterId))
                .findFirst().ifPresent(o -> view.bookings.userFilter.setValue(o));

        refreshFacilityTable();
        refreshFacilitySlots();
        refreshBookingHints();
        refreshBookingsTable();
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

    private static <T> T required(T value, String message) {
        if (value == null) {
            throw new BookingException(message);
        }
        return value;
    }

    /** Runs an action and reports its outcome (or the rule it violated) in the status bar. */
    private void handle(java.util.function.Supplier<String> action) {
        try {
            view.showInfo(action.get());
        } catch (BookingException | IllegalArgumentException e) {
            view.showError(e.getMessage());
        } finally {
            refreshAll();
        }
    }
}
