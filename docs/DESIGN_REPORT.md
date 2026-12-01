# Design Report (draft): Campus Facility Booking

CSE336s Software Design Patterns, Fall 2026. Scenario D.
Team: _TODO_.

## 1. Problem overview

Students and staff share a limited number of campus facilities: study rooms, meeting rooms, computer labs
and sports courts. Each facility has a type, a capacity and daily opening hours, divided into one-hour
slots. Users must be able to browse facilities and free slots, book a slot, list their bookings and cancel
or complete them, which makes the slot available again. Different user groups follow different booking
rules, and those rules change during the exam period. Several parts of the system must react when a booking
changes: the user receives a confirmation, an audit trail is kept and occupancy statistics are updated.
Invalid requests (overlapping slots, too many attendees, rule violations, invalid status changes) must be
rejected with a clear reason.

The application is written in Java 17 with a JavaFX GUI and an equivalent scripted console demo.
All data is held in memory.

## 2. Six design problems and the chosen patterns

### 2.1 Separating the UI from the business rules → MVC

*Problem.* The same rules must be usable from the JavaFX screens, from the console demo and from unit tests.
If booking logic lived in button handlers it would be duplicated and untestable.

*Solution.* The **Model** is the domain (`Booking`, `Facility`, `User`, `TimeSlot`), the rules
(`BookingService`) and its single entry point `CampusBookingFacade`. The **View** classes (`MainView` and
one class per tab) only build controls. The **Controller** (`MainController`) attaches handlers, converts form
input into facade calls, shows success or the error message in the status bar and refreshes the view. The
controller also registers as an observer, so a change made in one tab is immediately visible in all others.

### 2.2 Booking rules that vary by user group and period → Strategy

*Problem.* Students may book at most 2 hours, hold 2 active bookings, book 7 days ahead and may not book
meeting rooms; staff may book 4 hours, 5 bookings, 30 days ahead, any room; in the exam period students are
limited to one 3-hour booking in study rooms or labs. Hard-coding this as `if/switch` on the user category in
`BookingService` would make every new rule set a modification of the service.

*Solution.* `BookingPolicy` is the strategy interface with `validate(...)`. `StudentStandardPolicy`,
`StaffPriorityPolicy` and `ExamPeriodPolicy` are concrete strategies. `PolicyRegistry` holds which strategy is
assigned to each `UserCategory`. `BookingService` (the context) asks the registry for the user's policy and
calls it, without knowing the concrete class. The Policies tab reassigns strategies at runtime, which visibly
changes the outcome of the same request (demo step 6).

### 2.3 Several independent reactions to a booking change → Observer

*Problem.* After a booking is created, cancelled, completed, checked in, reinstated or rejected, the user must be
notified, the event must be logged, occupancy must be updated and the GUI refreshed. The service should not
call each of these directly, otherwise every new reaction requires editing the service.

*Solution.* `BookingEventPublisher` (subject) keeps a list of `BookingListener`s (observer) and pushes an immutable
`BookingEvent`. Concrete observers: `UserNotificationService` (per-user inbox), `AuditLogger` (chronological log),
`OccupancyMonitor` (active bookings and booked hours per facility, maintained only from events) and
`MainController` (view refresh). They do not know about each other.

### 2.4 Uniform operations with history and undo → Command

*Problem.* The UI issues several operations on bookings. We want a single way to execute them, a visible
operation history and the ability to undo a mistaken booking or cancellation.

*Solution.* `BookingCommand` (execute/undo/isUndoable/describe) with `CreateBookingCommand`,
`CancelBookingCommand`, `CheckInBookingCommand` and `CompleteBookingCommand`. `CommandManager` is the invoker:
it executes commands, records successful ones in the history and keeps an undo stack. `BookingService` is the
receiver. Undoing a create cancels the booking; undoing a cancel reinstates it (re-checking that the slot is still
free). Check-in and completion are not undoable and clear the undo stack, so older commands cannot be reversed
on a changed world. A command that fails is not recorded.

### 2.5 Status-dependent behaviour of a booking → State

*Problem.* Whether a booking can be checked in, completed, cancelled or reinstated depends on its status, and
whether it still blocks its slot depends on it too. Implementing this with a status enum leads to repeated
`switch` statements in many methods.

*Solution.* `Booking` is the context and delegates `checkIn/complete/cancel/reinstate/holdsSlot` to its
`BookingState`. `ConfirmedState`, `CheckedInState`, `CompletedState` and `CancelledState` implement only the
transitions they allow; `AbstractBookingState` rejects all others with a uniform message. The service relies
on `isActive()` (from `holdsSlot()`) for conflict checks and free-slot calculation, so cancelling or completing
automatically releases the slot.

### 2.6 A complex subsystem behind one interface → Facade

*Problem.* The booking subsystem consists of repositories, the policy registry, the event publisher and three
observers, the service and the command manager with four command types. The controller and the console demo
should not construct or coordinate these objects.

*Solution.* `CampusBookingFacade` wires the subsystem in its constructor and offers simple methods such as
`book`, `cancel`, `checkIn`, `complete`, `undoLast`, `freeSlots`, `assignPolicy`, `notificationsFor` and
`auditLog`. Internally `book` builds a `CreateBookingCommand` and runs it through the `CommandManager`.

## 3. Mapping of pattern roles to classes

| Pattern | Role | Class(es) |
|---------|------|-----------|
| MVC | Model | `BookingService`, `model.*`, repositories (accessed via `CampusBookingFacade`) |
| | View | `MainView`, `FacilitiesView`, `BookingFormView`, `BookingsView`, `UsersView`, `PoliciesView`, `ActivityView` |
| | Controller | `MainController` |
| Strategy | Strategy | `BookingPolicy` |
| | Concrete strategies | `StudentStandardPolicy`, `StaffPriorityPolicy`, `ExamPeriodPolicy` |
| | Context | `BookingService` (with `PolicyRegistry` holding the current assignment) |
| Observer | Subject | `BookingEventPublisher` |
| | Observer | `BookingListener` |
| | Concrete observers | `UserNotificationService`, `AuditLogger`, `OccupancyMonitor`, `MainController` |
| Command | Command | `BookingCommand` |
| | Concrete commands | `CreateBookingCommand`, `CancelBookingCommand`, `CheckInBookingCommand`, `CompleteBookingCommand` |
| | Invoker | `CommandManager` |
| | Receiver | `BookingService` |
| | Client | `CampusBookingFacade` |
| State | Context | `Booking` |
| | State | `BookingState` (`AbstractBookingState` for default rejections) |
| | Concrete states | `ConfirmedState`, `CheckedInState`, `CompletedState`, `CancelledState` |
| Facade | Facade | `CampusBookingFacade` |
| | Subsystem | `BookingService`, repositories, `PolicyRegistry`, `BookingEventPublisher` + observers, `CommandManager` + commands |

The UML class diagram, sequence diagram and state diagram are in the [README](../README.md).

## 4. Validation and invalid operations

`BookingService` applies the rules common to everybody before asking the policy: start/end on the hour, not in the
past, within opening hours, 1 ≤ attendees ≤ capacity, no overlap with an active booking of the facility (reported
as a *duplicate request* when it is the same user), and no overlapping booking of the same user elsewhere.
Rejections are published as `REJECTED` events, so they appear in the audit log and in the user's inbox.
Invalid status changes are rejected by the state objects.

## 5. How to run the demo

See "How to run" and "Demonstration sequence" in the README. `mvn compile exec:java -Dexec.args=--console` prints the
whole sequence with the pattern exercised at each step; `mvn javafx:run` starts the GUI; `mvn test` runs the
JUnit tests that cover every pattern.

## 6. Member contributions

_TODO_
