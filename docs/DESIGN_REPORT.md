# Design Report (draft): Campus Parking Management

CSE336s Software Design Patterns, Fall 2026. Scenario C.
Team: _TODO_.

## 1. Problem overview

The campus has a limited number of parking spaces spread over zones. Spaces have different categories: standard,
accessible, EV charging, motorcycle and staff-reserved. Drivers (students, staff and visitors) register their
vehicles and reserve a space for a period. A reservation is later completed when the vehicle leaves, or it is
cancelled; in both cases the space must become available again. Staff, students and visitors follow different
allocation and fee rules, and on event days special rules apply. Several parts of the system must react when a
reservation changes: the driver is notified, an audit trail is kept and occupancy statistics are updated.
Overlapping reservations and requests that break space/category rules must be rejected with a clear reason.

The application is written in Java 17 with a JavaFX GUI and an equivalent scripted console demo. All data is in memory.

## 2. Six design problems and the chosen patterns

### 2.1 Separating the UI from the parking rules → MVC

*Problem.* The same rules must work from the JavaFX screens, the console demo and the unit tests. Logic in button
handlers would be duplicated and untestable.

*Solution.* The **Model** is the domain (`ParkingSpace`, `Driver`, `Vehicle`, `Reservation`, `TimeSlot`), the rules
(`ParkingService`) and its entry point `CampusParkingFacade`. The **View** classes (`MainView` and one class per tab)
only build controls. The **Controller** (`MainController`) attaches handlers, turns form input into facade calls,
shows the result or the violated rule in the status bar and refreshes the view. It is also registered as an
observer, so a change made in one tab appears in all others.

### 2.2 Allocation and fee rules that vary by driver group → Strategy

*Problem.* Staff may use staff-reserved spaces for up to 10 hours for free; students pay 5 EGP/h, may not use staff
spaces and hold one reservation at a time; visitors pay 15 EGP/h for at most 3 hours; on event days a flat 50 EGP
applies. Hard-coding this with `if/switch` on the driver category inside `ParkingService` would make every new rule
set a modification of the service.

*Solution.* `ParkingPolicy` is the strategy interface with `validate(...)` (allocation rules) and `calculateFee(...)`
(fee rule). `StaffParkingPolicy`, `StudentParkingPolicy`, `VisitorParkingPolicy` and `EventDayPolicy` are the
concrete strategies. `PolicyRegistry` keeps which strategy is assigned to each `DriverCategory`. `ParkingService`
(the context) asks the registry for the driver's policy and uses it without knowing its class. The Policies tab
reassigns strategies at runtime, visibly changing the result and the fee of the same request (demo steps 3 and 5).

### 2.3 Several independent reactions to a reservation change → Observer

*Problem.* After a reservation is made, checked in, completed, cancelled, reinstated or rejected, the driver must be
notified, the event logged, occupancy updated and the GUI refreshed. The service should not call each of these.

*Solution.* `ParkingEventPublisher` (subject) keeps a list of `ParkingListener`s (observer) and pushes an immutable
`ParkingEvent`. Concrete observers: `DriverNotificationService` (inbox per driver), `AuditLogger` (chronological log),
`OccupancyMonitor` (active reservations, reserved hours and fees per zone, maintained only from events) and
`MainController` (view refresh). They do not know about each other.

### 2.4 Uniform operations with history and undo → Command

*Problem.* The UI issues several operations on reservations. We need one way to run them, a visible history and the
ability to undo a mistaken reservation or cancellation.

*Solution.* `ParkingCommand` (execute/undo/isUndoable/describe) with `ReserveSpaceCommand`,
`CancelReservationCommand`, `CheckInCommand` and `CompleteReservationCommand`. `CommandManager` is the invoker: it
executes commands, records successful ones and keeps an undo stack. `ParkingService` is the receiver. Undoing a
reserve cancels it; undoing a cancel reinstates it (re-checking that the space is still free). Check-in and
completion are not undoable and clear the undo stack. A failed command is not recorded.

### 2.5 Status-dependent behaviour of a reservation → State

*Problem.* Whether a reservation can be checked in, completed, cancelled or reinstated depends on its status, and so
does whether it still holds the space. A status enum would lead to repeated `switch` statements.

*Solution.* `Reservation` is the context and delegates to its `ReservationState`. `ConfirmedState`, `ParkedState`,
`CompletedState` and `CancelledState` implement only the transitions they allow; `AbstractReservationState` rejects
the others with a uniform message. The service relies on `isActive()` (from `holdsSpace()`) for overlap checks,
availability and free hours, so completing or cancelling releases the space automatically.

### 2.6 A complex subsystem behind one interface → Facade

*Problem.* The subsystem consists of repositories, the policy registry, the publisher and three observers, the
service and the command manager with four commands. The controller and the console demo should not build or
coordinate these.

*Solution.* `CampusParkingFacade` wires the subsystem in its constructor and offers simple methods such as `reserve`,
`cancel`, `checkIn`, `complete`, `undoLast`, `availableSpaces`, `capacitySummary`, `quoteFee`, `assignPolicy`,
`notificationsFor` and `auditLog`. Internally `reserve` creates a `ReserveSpaceCommand` and runs it through the
`CommandManager`.

## 3. Mapping of pattern roles to classes

| Pattern | Role | Class(es) |
|---------|------|-----------|
| MVC | Model | `ParkingService`, `model.*`, repositories (accessed via `CampusParkingFacade`) |
| | View | `MainView`, `SpacesView`, `ReservationFormView`, `ReservationsView`, `DriversView`, `PoliciesView`, `ActivityView` |
| | Controller | `MainController` |
| Strategy | Strategy | `ParkingPolicy` |
| | Concrete strategies | `StaffParkingPolicy`, `StudentParkingPolicy`, `VisitorParkingPolicy`, `EventDayPolicy` |
| | Context | `ParkingService` (with `PolicyRegistry` holding the current assignment) |
| Observer | Subject | `ParkingEventPublisher` |
| | Observer | `ParkingListener` |
| | Concrete observers | `DriverNotificationService`, `AuditLogger`, `OccupancyMonitor`, `MainController` |
| Command | Command | `ParkingCommand` |
| | Concrete commands | `ReserveSpaceCommand`, `CancelReservationCommand`, `CheckInCommand`, `CompleteReservationCommand` |
| | Invoker | `CommandManager` |
| | Receiver | `ParkingService` |
| | Client | `CampusParkingFacade` |
| State | Context | `Reservation` |
| | State | `ReservationState` (`AbstractReservationState` for default rejections) |
| | Concrete states | `ConfirmedState`, `ParkedState`, `CompletedState`, `CancelledState` |
| Facade | Facade | `CampusParkingFacade` |
| | Subsystem | `ParkingService`, repositories, `PolicyRegistry`, `ParkingEventPublisher` + observers, `CommandManager` + commands |

The UML class diagram, sequence diagram and state diagram are in the [README](../README.md).

## 4. Validation and invalid operations

Before consulting the policy, `ParkingService` applies the rules common to everybody: the vehicle must belong to the
driver; the period must start and end on the hour, not be in the past and lie within the space's reservable hours;
the space category must accept the vehicle type (`SpaceCategory.accepts`); accessible spaces need a permit; no
overlap with an active reservation of the same space (reported as a *duplicate request* when it is the same driver);
and the same vehicle may not be in two spaces at once. Rejections are published as `REJECTED` events, so they show
in the audit log and in the driver's inbox. Invalid status changes are rejected by the state objects.

## 5. How to run the demo

See "How to run" and "Demonstration sequence" in the README. `mvn compile exec:java -Dexec.args=--console` prints the
whole sequence with the pattern exercised at each step; `mvn javafx:run` starts the GUI; `mvn test` runs the JUnit
tests covering every pattern.

## 6. Member contributions

_TODO_
