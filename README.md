# Campus Parking Management

CSE336s Software Design Patterns, Fall 2026 course project.
**Scenario C: Campus Parking Management.** A Java application for allocating campus parking spaces and managing
short-term reservations, with a JavaFX user interface.

| Item | Value |
|------|-------|
| Team ID | _TODO_ |
| Members | _TODO (name, ID)_ |
| Scenario | C: Campus Parking Management |
| Java version | JDK 17 or newer (developed and tested with JDK 21) |
| UI | JavaFX 21 (plus a scripted console demo) |
| Build | Maven (opens directly in NetBeans) |

![Spaces screen](docs/screenshots/spaces.png)

## Features

* **Parking zones and spaces** with ID, zone, category (standard, accessible, EV charging, motorcycle,
  staff reserved) and reservable hours, divided into one-hour slots. Filter by zone and category, see which spaces
  are available for a period, the capacity per zone and the free hours of a space, and create new spaces.
* **Drivers and vehicles**: register drivers (student, staff, visitor, optional accessibility permit) and their
  vehicles (car, electric car, motorcycle) by plate number.
* **Reservations**: request a space for a vehicle and period (the fee is quoted before booking), list all
  reservations or one driver's, mark the vehicle as arrived, complete (vehicle left) or cancel. Completing or
  cancelling releases the space. The last reserve or cancel can be undone.
* **Four interchangeable allocation and fee policies**, assignable per driver category while the app is running:

  | Policy | Staff-reserved spaces | Max duration | Max active | Book ahead | Fee |
  |--------|-----------------------|--------------|------------|------------|-----|
  | Staff (default for staff) | yes | 10 h | 2 | 14 days | free |
  | Student (default for students) | no | 6 h | 1 | 7 days | 5 EGP/h (EV 8, motorcycle 2) |
  | Visitor (default for visitors) | no | 3 h | 1 | 2 days | 15 EGP/h (EV 20) |
  | Event day (switch on for any category) | no | 4 h | 1 | 1 day | flat 50 EGP |

* **Independent reactions to reservation events**: driver notifications (an inbox per driver), an audit log and an
  occupancy monitor (active reservations, reserved hours and fees per zone). The GUI also refreshes itself as an
  observer.
* **Invalid operations are rejected with a clear message**: overlapping reservations for the same space, duplicate
  requests, the same vehicle in two spaces at once, space/category violations (motorcycle in a car space, petrol car
  in an EV space, accessible space without a permit, staff space for non-staff), periods outside reservable hours or
  in the past, policy limits, invalid status changes (for example cancelling a parked vehicle's reservation), and
  duplicate drivers, plates or spaces.

## How to run

You need a JDK 17+ and Maven (NetBeans ships with Maven). Maven downloads JavaFX automatically.

**NetBeans:** File → Open Project → select this folder (it is recognised as a Maven project) → Run.
The main class is `edu.campus.parking.Main`.

**Command line:**

```bash
mvn javafx:run                                   # start the JavaFX GUI
mvn compile exec:java -Dexec.args=--console      # run the scripted console demonstration
mvn test                                         # run the unit tests
```

Sample data (in memory): 9 spaces in 3 zones (`A-01`, `A-02` standard, `A-03` accessible, `A-04` EV, `A-M1`
motorcycle in Zone A; `B-01`, `B-02` in Zone B; staff spaces `S-01`, `S-02` in Zone S), and 4 drivers:
`D001` Mona Ahmed (student, car `ABC-123`), `D002` Omar Khaled (student, motorcycle `MTR-77`),
`D003` Dr. Sara Hassan (staff, permit, electric car `EV-900`), `D004` Youssef Ali (visitor, car `VIS-321`).

## Demonstration sequence

The console demo (`--console`) performs exactly these steps and prints which pattern each one exercises.
The same sequence can be done by hand in the GUI (tab names in brackets). "Tomorrow" is the default date.

1. **Create spaces and drivers** [Spaces, Drivers & vehicles]: sample data is loaded; register Laila Mostafa (student)
   with car `LMN-555`. The Spaces tab shows capacity per zone for tomorrow 10:00-11:00 (all free).
2. **Reserve under the Student policy** [New reservation]: Mona, `ABC-123`, `A-01`, 09:00-12:00 → `R1001`, 15 EGP.
3. **Staff and Visitor policies**: Dr. Sara reserves staff space `S-01` 08:00-17:00 → `R1002`, free.
   Youssef (visitor) tries `S-02` → rejected (staff only); Youssef reserves `A-02` 10:00-12:00 → `R1003`, 30 EGP.
   The same 2-hour space costs 10 EGP for a student, 30 for a visitor, 0 for staff.
4. **Conflicting and invalid requests**: Laila `A-01` 10:00-11:00 → *overlapping reservation*; Mona repeats hers →
   *duplicate request*; Omar's motorcycle in `B-01`, Laila's car in EV space `A-04`, Laila in accessible `A-03`
   without a permit, Laila in staff space `S-02` → all rejected; Omar's motorcycle in `A-M1` → `R1004`.
5. **Swap a policy at runtime** [Policies]: set Student drivers to *Event day*. Laila's 5-hour request on `B-01` is
   rejected (max 4 h); 10:00-14:00 succeeds with the flat 50 EGP fee (`R1005`). Switch back to *Student*.
6. **Cancel and verify released capacity** [Reservations, Spaces]: capacity for 10:00-11:00 is shown, cancel
   `R1001`, `A-01` 09:00-11:00 is free again and Zone A has one more free space.
7. **Undo** [Reservations]: Undo last action → `R1001` is reinstated and the hours are taken again.
8. **Complete and invalid status changes (State)** [Reservations]: *Vehicle arrived* for `R1002`; *Cancel* → rejected
   (vehicle is parked); *Vehicle left (complete)* → space `S-01` released; complete again → rejected.
   Cancel `R1003`; *Vehicle arrived* on it → rejected.
9. **Reservations per driver** [Reservations → Show: driver].
10. **Notifications, audit log and occupancy** [Activity]: choose a driver to see their inbox; the audit log lists
    every event including rejections; the occupancy monitor shows active reservations, hours and fees per zone.
11. **Command history** [Reservations, right panel].

## Design patterns

Six patterns, all exercised by the running application (GUI and console demo).

| # | Pattern | Problem it solves here | Roles → classes |
|---|---------|------------------------|-----------------|
| 1 | **MVC** (compulsory) | Keep the parking rules independent of JavaFX so they can be tested and reused by the console demo, and keep the UI free of logic. | **Model**: `model.*`, `service.ParkingService`, reached through `facade.CampusParkingFacade`. **View**: `view.MainView` and its tab views (`SpacesView`, `ReservationFormView`, `ReservationsView`, `DriversView`, `PoliciesView`, `ActivityView`): layout only. **Controller**: `controller.MainController`: handles user actions, calls the model, updates the view. |
| 2 | **Strategy** (compulsory) | Allocation and fee rules differ for staff, students and visitors, and change on event days. Coding them as `if (category == …)` inside the service would mean editing the service for each new rule set. | **Strategy**: `policy.ParkingPolicy` (`validate` + `calculateFee`). **Concrete strategies**: `StaffParkingPolicy`, `StudentParkingPolicy`, `VisitorParkingPolicy`, `EventDayPolicy`. **Context**: `ParkingService.reserve()` uses the policy that `PolicyRegistry` currently assigns to the driver's category; the Policies tab swaps them at runtime. |
| 3 | **Observer** (compulsory) | When a reservation changes, several unrelated parts react (notify the driver, write the audit trail, update occupancy, refresh the GUI). The service must not depend on any of them. | **Subject**: `event.ParkingEventPublisher`. **Observer**: `event.ParkingListener`. **Concrete observers**: `DriverNotificationService`, `AuditLogger`, `OccupancyMonitor`, and `MainController`. **Event**: `ParkingEvent` (`RESERVED`, `CHECKED_IN`, `COMPLETED`, `CANCELLED`, `REINSTATED`, `REJECTED`). |
| 4 | **Command** | Operations must be issued uniformly from the UI, recorded in a history, and (reserve/cancel) undone. | **Command**: `command.ParkingCommand`. **Concrete commands**: `ReserveSpaceCommand`, `CancelReservationCommand`, `CheckInCommand`, `CompleteReservationCommand`. **Invoker**: `CommandManager` (history + undo stack). **Receiver**: `ParkingService`. **Client**: `CampusParkingFacade`. |
| 5 | **State** | Allowed operations depend on the reservation status (a parked vehicle's reservation cannot be cancelled, a completed one cannot change, only a cancelled one can be reinstated), and so does whether the space is still held. | **Context**: `model.Reservation`. **State**: `model.state.ReservationState`. **Concrete states**: `ConfirmedState`, `ParkedState`, `CompletedState`, `CancelledState` (default rejections in `AbstractReservationState`). `holdsSpace()` tells the service whether the space is still blocked. |
| 6 | **Facade** | The presentation layer would otherwise create and wire repositories, policies, the publisher and observers, the service and the commands itself. | **Facade**: `facade.CampusParkingFacade`. **Subsystem**: `ParkingService`, repositories, `PolicyRegistry`, `ParkingEventPublisher` + observers, `CommandManager` + commands. `MainController` and `ConsoleDemo` use only the facade. |

Breadth condition: Command and State are both from the required list; Facade is the third additional pattern.

### How the patterns work together (reserving a space)

```mermaid
sequenceDiagram
    actor U as Driver
    participant V as ReservationFormView
    participant C as MainController
    participant F as CampusParkingFacade
    participant CM as CommandManager
    participant Cmd as ReserveSpaceCommand
    participant S as ParkingService
    participant P as ParkingPolicy
    participant Pub as ParkingEventPublisher
    participant O as Observers
    U->>V: click "Reserve"
    V->>C: onAction
    C->>F: reserve(driver, plate, space, date, start, end)
    F->>CM: execute(new ReserveSpaceCommand(...))
    CM->>Cmd: execute()
    Cmd->>S: reserve(request)
    S->>S: common rules (overlap, vehicle/space category, permit, hours)
    S->>P: validate(driver, vehicle, space, slot, active, today)
    S->>P: calculateFee(space, slot)
    S->>S: new Reservation (state = CONFIRMED)
    S->>Pub: publish(RESERVED)
    Pub->>O: onParkingEvent() (notifications, audit, occupancy, controller)
    CM->>CM: push on undo stack, add to history
    C->>V: show status / refresh tables
```

## UML class diagram

```mermaid
classDiagram
    direction LR

    class MainView {
        <<View>>
    }
    class MainController {
        <<Controller>>
        +initialize()
        +onParkingEvent(event)
    }
    class CampusParkingFacade {
        <<Facade>>
        +reserve(...) Reservation
        +cancel(id)
        +checkIn(id)
        +complete(id)
        +undoLast()
        +availableSpaces(date, start, end)
        +assignPolicy(category, name)
    }
    MainController --> MainView : updates
    MainController --> CampusParkingFacade : calls
    MainController ..|> ParkingListener

    class Driver {
        -String id
        -String name
        -DriverCategory category
        -boolean accessibilityPermit
        +vehicle(plate) Vehicle
    }
    class Vehicle {
        -String plate
        -VehicleType type
    }
    class ParkingSpace {
        -String id
        -String zone
        -SpaceCategory category
        +dailySlots(date) List~TimeSlot~
    }
    class SpaceCategory {
        <<enumeration>>
        +accepts(VehicleType) boolean
    }
    class TimeSlot {
        -LocalDate date
        -LocalTime start
        -LocalTime end
        +overlaps(other) boolean
    }
    class Reservation {
        <<State context>>
        -String id
        -int fee
        +checkIn()
        +complete()
        +cancel()
        +reinstate()
        +isActive() boolean
    }
    Driver "1" o-- "*" Vehicle
    ParkingSpace --> SpaceCategory
    Reservation --> Driver
    Reservation --> Vehicle
    Reservation --> ParkingSpace
    Reservation --> TimeSlot
    Reservation --> ReservationState : state

    class ReservationState {
        <<interface>>
        +checkIn(r)
        +complete(r)
        +cancel(r)
        +reinstate(r)
        +holdsSpace() boolean
    }
    class AbstractReservationState {
        <<abstract>>
    }
    AbstractReservationState ..|> ReservationState
    ConfirmedState --|> AbstractReservationState
    ParkedState --|> AbstractReservationState
    CompletedState --|> AbstractReservationState
    CancelledState --|> AbstractReservationState

    class ParkingPolicy {
        <<interface>>
        +validate(driver, vehicle, space, slot, active, today)
        +calculateFee(space, slot) int
    }
    StaffParkingPolicy ..|> ParkingPolicy
    StudentParkingPolicy ..|> ParkingPolicy
    VisitorParkingPolicy ..|> ParkingPolicy
    EventDayPolicy ..|> ParkingPolicy
    class PolicyRegistry {
        +assign(category, name)
        +policyFor(category) ParkingPolicy
    }
    PolicyRegistry o--> ParkingPolicy

    class ParkingEventPublisher {
        <<Subject>>
        +subscribe(listener)
        +publish(event)
    }
    class ParkingListener {
        <<interface>>
        +onParkingEvent(event)
    }
    ParkingEventPublisher o--> ParkingListener
    DriverNotificationService ..|> ParkingListener
    AuditLogger ..|> ParkingListener
    OccupancyMonitor ..|> ParkingListener

    class ParkingCommand {
        <<interface>>
        +execute()
        +undo()
        +isUndoable() boolean
    }
    class CommandManager {
        <<Invoker>>
        +execute(command)
        +undo()
    }
    ReserveSpaceCommand ..|> ParkingCommand
    CancelReservationCommand ..|> ParkingCommand
    CheckInCommand ..|> ParkingCommand
    CompleteReservationCommand ..|> ParkingCommand
    CommandManager o--> ParkingCommand
    ParkingCommand --> ParkingService : receiver

    class ParkingService {
        <<Model>>
        +reserve(request) Reservation
        +cancel(id)
        +complete(id)
        +checkIn(id)
        +reinstate(id)
        +availableSpaces(period)
        +freeSlots(spaceId, date)
    }
    ParkingService --> PolicyRegistry : strategy context
    ParkingService --> ParkingEventPublisher : publishes
    ParkingService --> ReservationRepository
    ParkingService --> SpaceRepository
    ParkingService --> DriverRepository
    ParkingService ..> Reservation : creates

    CampusParkingFacade --> ParkingService
    CampusParkingFacade --> CommandManager
    CampusParkingFacade --> PolicyRegistry
    CampusParkingFacade --> ParkingEventPublisher
```

Reservation state machine:

```mermaid
stateDiagram-v2
    [*] --> CONFIRMED : reserve
    CONFIRMED --> PARKED : checkIn (vehicle arrived)
    CONFIRMED --> COMPLETED : complete
    CONFIRMED --> CANCELLED : cancel
    PARKED --> COMPLETED : complete (vehicle left)
    CANCELLED --> CONFIRMED : reinstate (undo)
    COMPLETED --> [*]
```

## SOLID in this design

* **Single responsibility**: views only lay out controls, the controller only translates UI events, `ParkingService`
  holds the rules common to everybody, each policy holds one rule set, each observer has one reaction, repositories
  only store data.
* **Open/closed**: a new policy, observer, command or reservation state is a new class; the service and the controller
  do not change.
* **Liskov substitution**: any `ParkingPolicy`, `ParkingListener`, `ParkingCommand` or `ReservationState`
  implementation can replace another without the caller noticing.
* **Interface segregation**: small, focused interfaces (`ParkingListener` has one method; `ParkingPolicy` has
  allocation and fee operations only).
* **Dependency inversion**: `ParkingService` depends on the `ParkingPolicy` and publisher abstractions and receives its
  collaborators (including a `Clock`, which makes the tests deterministic) through its constructor.

## Project structure

```
src/main/java/edu/campus/parking/
├── Main.java                 entry point (GUI, or --console demo)
├── app/                      ParkingApp (JavaFX), SampleData, ConsoleDemo
├── model/                    Driver, Vehicle, ParkingSpace, TimeSlot, Reservation, enums, ParkingException
│   └── state/                State pattern: ReservationState + 4 concrete states
├── policy/                   Strategy pattern: ParkingPolicy + 4 policies, PolicyRegistry
├── event/                    Observer pattern: publisher, listener, event, 3 observers
├── command/                  Command pattern: 4 commands, CommandManager
├── service/                  ParkingService (core business rules)
├── repository/               in-memory repositories
├── facade/                   CampusParkingFacade
├── controller/               MainController (MVC controller)
└── view/                     JavaFX views (MVC view)
src/test/java/                JUnit 5 tests covering all six patterns
docs/                         design report draft, screenshots
```

See [docs/DESIGN_REPORT.md](docs/DESIGN_REPORT.md) for the report draft.

## Team contributions

_TODO: list what each member did._
