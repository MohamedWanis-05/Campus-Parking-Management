# Campus Parking Management
 
A Java desktop application for allocating campus parking spaces and managing short-term reservations. It has a JavaFX interface and a scripted console demo, both built on the same in-memory model.
 
| | |
|---|---|
| Course | CSE336s Software Design Patterns, Fall 2026 |
| Scenario | C: Campus Parking Management |
| Team ID | `[TEAM ID]` |
| Members | Mohamed Mahmoud Nasr (2300927), Wessam Ayman (2300627), Omar Ahmed Mohamed (2300164), Yahia Mohamed Nabil (2300644), Ziad Moried Mohamed (2300135) |
 
![Spaces tab](docs/screenshots/spaces.png)
 
## Features
 
- **Spaces:** filter by zone and category, check availability for a period, add new spaces.
- **Drivers and vehicles:** register students, staff and visitors with cars, electric cars or motorcycles.
- **Reservations:** quote the fee, reserve, check in, complete or cancel, and undo a reserve or cancel.
- **Policies:** swap allocation and fee rules per driver category while the application runs.
- **Activity:** driver inboxes, an audit log and occupancy per zone.
- **Validation:** overlaps, rule violations and illegal status changes are rejected with a clear message.
 
## Design patterns
 
| Pattern | Purpose here | Main classes |
|---|---|---|
| MVC | Keeps parking rules independent of JavaFX | `MainView`, `MainController`, `ParkingService` |
| Strategy | Different rules and fees per driver category | `ParkingPolicy`, `PolicyRegistry` |
| Observer | Independent reactions to each reservation change | `ParkingEventPublisher`, `ParkingListener` |
| Command | One way to run, record and undo operations | `ParkingCommand`, `CommandManager` |
| State | Allows only legal status changes | `Reservation`, `ReservationState` |
| Facade | One entry point that builds the subsystem | `CampusParkingFacade` |
 
See the [design report](docs/Design_Report_Campus_Parking.docx) for the reasoning.
 
## UML class diagram
 
Colours: MVC pink, Strategy yellow, Observer blue, Command purple, State green, Facade turquoise. This view shows the main classes; [UML.pdf](docs/UML.pdf) has the detailed version.
 
```mermaid
---
config:
  class:
    hideEmptyMembersBox: true
---
classDiagram
    direction LR
 
    class MainView {
        <<View>>
        +showInfo(msg)
        +showError(msg)
    }
    class MainController {
        <<Controller>>
        +initialize()
        +onParkingEvent(event)
    }
    MainView *-- SpacesView
    MainView *-- ReservationFormView
    MainView *-- ReservationsView
    MainView *-- DriversView
    MainView *-- PoliciesView
    MainView *-- ActivityView
    MainController --> MainView : updates
    MainController --> CampusParkingFacade : calls
    MainController ..|> ParkingListener
 
    class CampusParkingFacade {
        <<Facade>>
        +reserve(...) Reservation
        +cancel(id)
        +checkIn(id)
        +complete(id)
        +undoLast() String
        +assignPolicy(category, policyName)
        +addParkingListener(listener)
    }
    ConsoleDemo --> CampusParkingFacade
    CampusParkingFacade *-- CommandManager
    CampusParkingFacade *-- ParkingService
    CampusParkingFacade *-- PolicyRegistry
    CampusParkingFacade *-- ParkingEventPublisher
    CampusParkingFacade *-- DriverNotificationService
    CampusParkingFacade *-- AuditLogger
    CampusParkingFacade *-- OccupancyMonitor
 
    class CommandManager {
        <<Invoker>>
        +execute(command)
        +undo() String
    }
    class ParkingCommand {
        <<interface>>
        +execute()
        +undo()
        +isUndoable() boolean
        +describe() String
    }
    CommandManager o-- ParkingCommand
    ReserveSpaceCommand ..|> ParkingCommand
    CancelReservationCommand ..|> ParkingCommand
    CheckInCommand ..|> ParkingCommand
    CompleteReservationCommand ..|> ParkingCommand
    ReserveSpaceCommand --> ParkingService
    CancelReservationCommand --> ParkingService
    CheckInCommand --> ParkingService
    CompleteReservationCommand --> ParkingService
 
    class ParkingService {
        <<Model>>
        +reserve(request) Reservation
        +cancel(id) Reservation
        +checkIn(id) Reservation
        +complete(id) Reservation
        +reinstate(id) Reservation
    }
    ParkingService *-- DriverRepository
    ParkingService *-- SpaceRepository
    ParkingService *-- ReservationRepository
    ParkingService --> PolicyRegistry
    ParkingService ..> ParkingPolicy : uses
    ParkingService --> ParkingEventPublisher
    ParkingService ..> Reservation : creates
 
    class PolicyRegistry {
        +assign(category, policyName)
        +policyFor(category) ParkingPolicy
    }
    class ParkingPolicy {
        <<interface>>
        +validate(...)
        +calculateFee(space, slot) int
    }
    PolicyRegistry o-- ParkingPolicy
    StaffParkingPolicy ..|> ParkingPolicy
    StudentParkingPolicy ..|> ParkingPolicy
    VisitorParkingPolicy ..|> ParkingPolicy
    EventDayPolicy ..|> ParkingPolicy
 
    class ParkingEventPublisher {
        <<Subject>>
        +subscribe(listener)
        +publish(event)
    }
    class ParkingListener {
        <<interface>>
        +onParkingEvent(event)
    }
    ParkingEventPublisher o-- ParkingListener
    DriverNotificationService ..|> ParkingListener
    AuditLogger ..|> ParkingListener
    OccupancyMonitor ..|> ParkingListener
 
    class Reservation {
        <<Context>>
        +checkIn()
        +complete()
        +cancel()
        +reinstate()
        +isActive() boolean
    }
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
    Reservation --> ReservationState : state
    AbstractReservationState ..|> ReservationState
    ConfirmedState --|> AbstractReservationState
    ParkedState --|> AbstractReservationState
    CompletedState --|> AbstractReservationState
    CancelledState --|> AbstractReservationState
 
    Reservation --> Driver
    Reservation --> Vehicle
    Reservation --> ParkingSpace
    Reservation --> TimeSlot
    Driver "1" *-- "*" Vehicle : owns
 
    style MainView fill:#FFD9D9,stroke:#333,color:#111
    style MainController fill:#FFD9D9,stroke:#333,color:#111
    style SpacesView fill:#FFD9D9,stroke:#333,color:#111
    style ReservationFormView fill:#FFD9D9,stroke:#333,color:#111
    style ReservationsView fill:#FFD9D9,stroke:#333,color:#111
    style DriversView fill:#FFD9D9,stroke:#333,color:#111
    style PoliciesView fill:#FFD9D9,stroke:#333,color:#111
    style ActivityView fill:#FFD9D9,stroke:#333,color:#111
    style ParkingPolicy fill:#FFF6A3,stroke:#333,color:#111
    style PolicyRegistry fill:#FFF6A3,stroke:#333,color:#111
    style StaffParkingPolicy fill:#FFF6A3,stroke:#333,color:#111
    style StudentParkingPolicy fill:#FFF6A3,stroke:#333,color:#111
    style VisitorParkingPolicy fill:#FFF6A3,stroke:#333,color:#111
    style EventDayPolicy fill:#FFF6A3,stroke:#333,color:#111
    style ParkingEventPublisher fill:#DCE3FF,stroke:#333,color:#111
    style ParkingListener fill:#DCE3FF,stroke:#333,color:#111
    style DriverNotificationService fill:#DCE3FF,stroke:#333,color:#111
    style AuditLogger fill:#DCE3FF,stroke:#333,color:#111
    style OccupancyMonitor fill:#DCE3FF,stroke:#333,color:#111
    style ParkingCommand fill:#F1D9FF,stroke:#333,color:#111
    style CommandManager fill:#F1D9FF,stroke:#333,color:#111
    style ReserveSpaceCommand fill:#F1D9FF,stroke:#333,color:#111
    style CancelReservationCommand fill:#F1D9FF,stroke:#333,color:#111
    style CheckInCommand fill:#F1D9FF,stroke:#333,color:#111
    style CompleteReservationCommand fill:#F1D9FF,stroke:#333,color:#111
    style Reservation fill:#DDFFC0,stroke:#333,color:#111
    style ReservationState fill:#DDFFC0,stroke:#333,color:#111
    style AbstractReservationState fill:#DDFFC0,stroke:#333,color:#111
    style ConfirmedState fill:#DDFFC0,stroke:#333,color:#111
    style ParkedState fill:#DDFFC0,stroke:#333,color:#111
    style CompletedState fill:#DDFFC0,stroke:#333,color:#111
    style CancelledState fill:#DDFFC0,stroke:#333,color:#111
    style CampusParkingFacade fill:#B8F5EC,stroke:#333,color:#111
    style ConsoleDemo fill:#FFFFFF,stroke:#333,color:#111
    style ParkingService fill:#FFFFFF,stroke:#333,color:#111
    style DriverRepository fill:#FFFFFF,stroke:#333,color:#111
    style SpaceRepository fill:#FFFFFF,stroke:#333,color:#111
    style ReservationRepository fill:#FFFFFF,stroke:#333,color:#111
    style Driver fill:#FFFFFF,stroke:#333,color:#111
    style Vehicle fill:#FFFFFF,stroke:#333,color:#111
    style ParkingSpace fill:#FFFFFF,stroke:#333,color:#111
    style TimeSlot fill:#FFFFFF,stroke:#333,color:#111
```
 
## Requirements
 
- JDK 17 or newer
- Maven (bundled with NetBeans)
- JavaFX 21 and JUnit 5, downloaded by Maven
 
## Setup and run
 
```bash
git clone https://github.com/MohamedWanis-05/Campus-Parking-Management.git
cd Campus-Parking-Management
 
mvn javafx:run                                   # JavaFX application
mvn compile exec:java "-Dexec.args=--console"    # scripted console demo
mvn test                                         # unit tests
```
 
**NetBeans:** File → Open Project → select the folder → Run. The main class is `edu.campus.parking.Main`.
 
## Demonstration sequence
 
The console demo runs these steps in this order and prints the same step numbers. Each step can also be done by hand in the GUI, which exercises MVC. Dates default to tomorrow.
 
| Step | Action | Expected result | Patterns |
|---|---|---|---|
| 1 | Load sample data; register Laila (student, car `LMN-555`) | 9 spaces in 3 zones, all free; 5 drivers | Facade |
| 2 | Mona reserves `A-01`, 09:00–12:00 | `R1001`, 15 EGP | Command, Strategy, State, Observer |
| 3 | Sara reserves `S-01`, 08:00–17:00; Youssef tries `S-02`, then reserves `A-02`, both 10:00–12:00 | `R1002`, free; `S-02` rejected; `R1003`, 30 EGP | Strategy |
| 4 | Laila requests `A-01`, 10:00–11:00; Mona repeats her request; Omar's motorcycle requests `B-01`; Laila requests `A-04`, `A-03` and `S-02`; Omar reserves `A-M1`, 09:00–11:00 | First six rejected; `R1004`, 4 EGP | Strategy, Observer |
| 5 | Switch students to Event day; Laila requests `B-01` for 10:00–15:00, then 10:00–14:00; switch back to Student | 5 h rejected; `R1005`, flat 50 EGP | Strategy |
| 6 | Cancel `R1001` | Zone A has one more free space at 10:00–11:00 | Command, State, Observer |
| 7 | Undo the cancellation | `R1001` is CONFIRMED again | Command, State |
| 8 | Check in `R1002`, cancel it, complete it, complete it again; cancel `R1003`, then check it in | Cancel while parked, second completion and check-in after cancelling are rejected | State |
| 9 | List reservations per driver | Each reservation with its fee and status | Facade |
| 10–12 | Show inboxes, audit log and occupancy | All three reflect the same events | Observer |
| 13 | Show the command history | 10 entries, including the undo | Command |
 
## Project structure
 
```text
src/main/java/edu/campus/parking/
├── Main.java      entry point (GUI, or --console)
├── app/           JavaFX application, sample data, console demo
├── model/         domain classes; model/state/ holds the State pattern
├── policy/        Strategy
├── event/         Observer
├── command/       Command
├── service/       ParkingService (core rules)
├── repository/    in-memory storage
├── facade/        Facade
├── controller/    MVC controller
└── view/          MVC views
src/test/java/     JUnit 5 tests
docs/              design report, UML class diagram, screenshots
```
 
