# Campus Facility Booking

CSE336s Software Design Patterns, Fall 2026 course project.
**Scenario D: Campus Facility Booking.** A Java application for reserving shared campus facilities
(study rooms, meeting rooms, computer labs and sports courts), with a JavaFX user interface.

| Item | Value |
|------|-------|
| Team ID | _TODO_ |
| Members | _TODO (name, ID)_ |
| Scenario | D: Campus Facility Booking |
| Java version | JDK 17 or newer (developed and tested with JDK 21) |
| UI | JavaFX 21 (plus a scripted console demo) |
| Build | Maven (opens directly in NetBeans) |

![Facilities screen](docs/screenshots/facilities.png)

## Features

* **Facilities** with ID, name, type, capacity and opening hours, divided into one-hour time slots.
  Browse and search them by type and minimum capacity, see the free slots of any day, and create new facilities.
* **Users** (students and staff) can be registered and listed.
* **Bookings**: book a facility for a date and time range with a number of attendees, list all bookings or one
  user's bookings, then check in, complete or cancel them. Cancelling or completing releases the slot.
  The last create or cancel can be undone.
* **Three interchangeable booking policies**, assignable per user category while the app is running:

  | Policy | Max duration | Max active bookings | Book ahead | Facility types |
  |--------|--------------|---------------------|------------|----------------|
  | Student standard (default for students) | 2 h | 2 | 7 days | all except meeting rooms |
  | Staff priority (default for staff) | 4 h | 5 | 30 days | all |
  | Exam period | 3 h | 1 | 3 days | study rooms and computer labs only |

* **Independent reactions to booking events**: user notifications (inbox per user), an audit log, and an
  occupancy monitor. The GUI also refreshes itself as an observer.
* **Invalid operations are rejected with a clear message**: overlapping slots, double booking by the same user,
  attendees above capacity, slots outside opening hours or in the past, policy violations, invalid status
  changes (for example cancelling a checked-in booking or completing a completed one), duplicate users/facilities.

## How to run

You need a JDK 17+ and Maven (NetBeans ships with Maven). Maven downloads JavaFX automatically.

**NetBeans:** File → Open Project → select this folder (it is recognised as a Maven project) → Run.
The main class is `edu.campus.booking.Main`.

**Command line:**

```bash
mvn javafx:run                                   # start the JavaFX GUI
mvn compile exec:java -Dexec.args=--console      # run the scripted console demonstration
mvn test                                         # run the unit tests
```

The app starts with sample data: 5 facilities (`SR-101`, `SR-102`, `MR-201`, `LAB-301`, `CT-01`) and 3 users
(`U001` Mona Ahmed, student; `U002` Omar Khaled, student; `U003` Dr. Sara Hassan, staff).
Everything is kept in memory.

## Demonstration sequence

The console demo (`--console`) performs exactly these steps and prints which pattern each one exercises.
The same sequence can be done by hand in the GUI (tab names in brackets); "tomorrow" is the default date.

1. **Create facilities and time slots** [Facilities]: sample data is loaded; optionally add a facility, e.g.
   `SR-103`, Study Room C, capacity 4. Select Study Room A to see its free slots for tomorrow.
2. **Book under the student policy** [New booking]: Mona, Study Room A, 10:00-12:00, 4 attendees → `B1001` confirmed.
3. **Book under the staff policy** [New booking]: Dr. Sara, Meeting Room 1, 10:00-13:00, 8 attendees → `B1002`
   confirmed (3 hours and a meeting room are allowed for staff).
4. **Same request rejected under the student policy**: Omar, Meeting Room 1 → rejected (meeting rooms are for staff);
   Omar, Study Room B 14:00-17:00 → rejected (students max 2 h).
5. **Invalid requests**: Omar, Study Room A 11:00-12:00 → *time slot conflict* with `B1001`;
   Omar, Study Room B with 8 attendees → *excessive capacity*; Mona repeats her booking → *duplicate request*.
6. **Swap a policy at runtime** [Policies]: set the student policy to *Exam period*; now Omar's 3-hour Study Room B
   booking (14:00-17:00) succeeds (`B1003`), but a second booking is rejected (max 1). Switch back to *Student standard*.
7. **Cancel a booking and show the released slot** [Bookings]: select `B1001` → Cancel. Study Room A 10:00 and
   11:00 appear again in the free slots.
8. **Undo** [Bookings]: Undo last action → `B1001` is reinstated and the slots are taken again.
9. **Lifecycle (State)** [Bookings]: check in `B1002`; try to cancel it → rejected; complete it; try to complete it
   again → rejected. Cancel `B1003`; try to check it in → rejected.
10. **List each user's bookings** [Bookings → Show: user].
11. **Notifications, audit log and occupancy** [Activity]: choose a user to see their inbox; the audit log lists
    every event including rejections; the occupancy monitor shows active bookings and booked hours per facility.
12. **Command history** [Bookings, right panel].

## Design patterns

Six patterns are implemented and all are exercised by the running application (GUI and console demo).

| # | Pattern | Problem it solves here | Roles → classes |
|---|---------|------------------------|-----------------|
| 1 | **MVC** (compulsory) | Keep the business rules independent of JavaFX so they can be tested and reused by the console demo, and keep the UI free of logic. | **Model**: `model.*`, `service.BookingService`, reached through `facade.CampusBookingFacade`. **View**: `view.MainView` and its tab views (`FacilitiesView`, `BookingFormView`, `BookingsView`, `UsersView`, `PoliciesView`, `ActivityView`): layout only. **Controller**: `controller.MainController`: handles button actions, calls the model, updates the view. |
| 2 | **Strategy** (compulsory) | Booking rules differ between user groups and periods (normal semester vs. exams) and must be changeable without editing the booking service or adding `if (category == …)` chains. | **Strategy**: `policy.BookingPolicy`. **Concrete strategies**: `StudentStandardPolicy`, `StaffPriorityPolicy`, `ExamPeriodPolicy`. **Context**: `BookingService.createBooking()` uses the policy that `PolicyRegistry` currently assigns to the user's category; the Policies tab swaps them at runtime. |
| 3 | **Observer** (compulsory) | When a booking changes, several unrelated parts must react (notify the user, write the audit trail, update occupancy statistics, refresh the GUI). The booking service must not depend on any of them. | **Subject**: `event.BookingEventPublisher`. **Observer**: `event.BookingListener`. **Concrete observers**: `UserNotificationService`, `AuditLogger`, `OccupancyMonitor`, and `MainController` (refreshes the view). **Event**: `BookingEvent` (`CREATED`, `CHECKED_IN`, `COMPLETED`, `CANCELLED`, `REINSTATED`, `REJECTED`). |
| 4 | **Command** | User operations need to be issued uniformly from the UI, recorded in a history and (for create/cancel) undone. | **Command**: `command.BookingCommand`. **Concrete commands**: `CreateBookingCommand`, `CancelBookingCommand`, `CheckInBookingCommand`, `CompleteBookingCommand`. **Invoker**: `CommandManager` (history and undo stack). **Receiver**: `BookingService`. **Client**: `CampusBookingFacade`. |
| 5 | **State** | A booking's allowed operations depend on its status (a checked-in booking cannot be cancelled, a completed one cannot change, only a cancelled one can be reinstated). Without the pattern this becomes scattered `switch(status)` code. | **Context**: `model.Booking`. **State**: `model.state.BookingState`. **Concrete states**: `ConfirmedState`, `CheckedInState`, `CompletedState`, `CancelledState` (defaults that reject a transition live in `AbstractBookingState`). `holdsSlot()` tells the service whether the booking still blocks its slot. |
| 6 | **Facade** | The presentation layer would otherwise have to create and wire repositories, policies, the publisher, observers, the service and commands itself. | **Facade**: `facade.CampusBookingFacade`. **Subsystem**: `BookingService`, the repositories, `PolicyRegistry`, `BookingEventPublisher` and its observers, `CommandManager` and the commands. Both `MainController` and `ConsoleDemo` use only the facade. |

Breadth condition: Command and State are both from the required list; Facade is the third additional pattern.

### How the patterns work together (booking a slot)

```mermaid
sequenceDiagram
    actor U as User
    participant V as BookingFormView
    participant C as MainController
    participant F as CampusBookingFacade
    participant CM as CommandManager
    participant Cmd as CreateBookingCommand
    participant S as BookingService
    participant P as BookingPolicy
    participant Pub as BookingEventPublisher
    participant O as Observers
    U->>V: click "Book"
    V->>C: onAction
    C->>F: book(user, facility, date, start, end, attendees)
    F->>CM: execute(new CreateBookingCommand(...))
    CM->>Cmd: execute()
    Cmd->>S: createBooking(request)
    S->>S: common rules (conflict, capacity, hours)
    S->>P: validate(user, facility, slot, activeBookings, today)
    S->>S: new Booking (state = CONFIRMED)
    S->>Pub: publish(CREATED)
    Pub->>O: onBookingEvent() (notifications, audit, occupancy, controller)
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
        +onBookingEvent(event)
    }
    class CampusBookingFacade {
        <<Facade>>
        +book(...) Booking
        +cancel(id)
        +checkIn(id)
        +complete(id)
        +undoLast()
        +freeSlots(facilityId, date)
        +assignPolicy(category, name)
    }
    MainController --> MainView : updates
    MainController --> CampusBookingFacade : calls
    MainController ..|> BookingListener

    class User {
        -String id
        -String name
        -UserCategory category
    }
    class Facility {
        -String id
        -String name
        -FacilityType type
        -int capacity
        -LocalTime openingTime
        -LocalTime closingTime
        +dailySlots(date) List~TimeSlot~
    }
    class TimeSlot {
        -LocalDate date
        -LocalTime start
        -LocalTime end
        +overlaps(other) boolean
    }
    class Booking {
        <<State context>>
        -String id
        -int attendees
        +checkIn()
        +complete()
        +cancel()
        +reinstate()
        +isActive() boolean
    }
    Booking --> User
    Booking --> Facility
    Booking --> TimeSlot
    Booking --> BookingState : state

    class BookingState {
        <<interface>>
        +checkIn(booking)
        +complete(booking)
        +cancel(booking)
        +reinstate(booking)
        +holdsSlot() boolean
    }
    class AbstractBookingState {
        <<abstract>>
    }
    AbstractBookingState ..|> BookingState
    ConfirmedState --|> AbstractBookingState
    CheckedInState --|> AbstractBookingState
    CompletedState --|> AbstractBookingState
    CancelledState --|> AbstractBookingState

    class BookingPolicy {
        <<interface>>
        +validate(user, facility, slot, active, today)
    }
    StudentStandardPolicy ..|> BookingPolicy
    StaffPriorityPolicy ..|> BookingPolicy
    ExamPeriodPolicy ..|> BookingPolicy
    class PolicyRegistry {
        +assign(category, name)
        +policyFor(category) BookingPolicy
    }
    PolicyRegistry o--> BookingPolicy

    class BookingEventPublisher {
        <<Subject>>
        +subscribe(listener)
        +publish(event)
    }
    class BookingListener {
        <<interface>>
        +onBookingEvent(event)
    }
    BookingEventPublisher o--> BookingListener
    UserNotificationService ..|> BookingListener
    AuditLogger ..|> BookingListener
    OccupancyMonitor ..|> BookingListener

    class BookingCommand {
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
    CreateBookingCommand ..|> BookingCommand
    CancelBookingCommand ..|> BookingCommand
    CheckInBookingCommand ..|> BookingCommand
    CompleteBookingCommand ..|> BookingCommand
    CommandManager o--> BookingCommand
    BookingCommand --> BookingService : receiver

    class BookingService {
        <<Model>>
        +createBooking(request) Booking
        +cancel(id)
        +complete(id)
        +checkIn(id)
        +reinstate(id)
        +freeSlots(facilityId, date)
    }
    BookingService --> PolicyRegistry : strategy context
    BookingService --> BookingEventPublisher : publishes
    BookingService --> BookingRepository
    BookingService --> FacilityRepository
    BookingService --> UserRepository
    BookingService ..> Booking : creates

    CampusBookingFacade --> BookingService
    CampusBookingFacade --> CommandManager
    CampusBookingFacade --> PolicyRegistry
    CampusBookingFacade --> BookingEventPublisher
```

Booking state machine:

```mermaid
stateDiagram-v2
    [*] --> CONFIRMED : create
    CONFIRMED --> CHECKED_IN : checkIn
    CONFIRMED --> COMPLETED : complete
    CONFIRMED --> CANCELLED : cancel
    CHECKED_IN --> COMPLETED : complete
    CANCELLED --> CONFIRMED : reinstate (undo)
    COMPLETED --> [*]
```

## SOLID in this design

* **Single responsibility**: views only lay out controls, the controller only translates UI events, `BookingService`
  holds the rules that apply to everybody, each policy holds one rule set, each observer has one reaction,
  repositories only store data.
* **Open/closed**: a new policy, observer, command or booking state is a new class; `BookingService` and the
  controller do not change.
* **Liskov substitution**: any `BookingPolicy`, `BookingListener`, `BookingCommand` or `BookingState`
  implementation can replace another without the caller noticing.
* **Interface segregation**: small, focused interfaces (`BookingListener` has one method, `BookingPolicy` two queries
  and one check).
* **Dependency inversion**: `BookingService` depends on the `BookingPolicy` and publisher abstractions and receives
  its collaborators (including a `Clock`, which makes the tests deterministic) through its constructor.

## Project structure

```
src/main/java/edu/campus/booking/
├── Main.java                 entry point (GUI, or --console demo)
├── app/                      FacilityBookingApp (JavaFX), SampleData, ConsoleDemo
├── model/                    User, Facility, TimeSlot, Booking, BookingRequest, enums, BookingException
│   └── state/                State pattern: BookingState + 4 concrete states
├── policy/                   Strategy pattern: BookingPolicy + 3 policies, PolicyRegistry
├── event/                    Observer pattern: publisher, listener, event, 3 observers
├── command/                  Command pattern: 4 commands, CommandManager
├── service/                  BookingService (core business rules)
├── repository/               in-memory repositories
├── facade/                   CampusBookingFacade
├── controller/               MainController (MVC controller)
└── view/                     JavaFX views (MVC view)
src/test/java/                JUnit 5 tests covering all six patterns
docs/                         design report draft, screenshots
```

See [docs/DESIGN_REPORT.md](docs/DESIGN_REPORT.md) for the report draft.

## Team contributions

_TODO: list what each member did._
