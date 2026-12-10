# Hotel Reservation System

A Java desktop application for managing hotel rooms, customers and reservations. It has a Swing GUI, stores its data in a local SQLite database, and was built as a group project for the Java Programming course.

## Features

- **Search rooms** by check-in / check-out date, room type and maximum price per night. Only rooms that are free for the whole stay are shown.
- **Make a reservation** straight from the search results by choosing a customer and a room.
- **Modify or cancel** an active reservation. When dates change, the price is recalculated and clashes with other bookings are rejected.
- **Manage customers**: add, edit, delete and view booking history. Deleting is refused while a customer still has active bookings.
- **Automatic pricing**: nights × rate, 10% off for stays of 7+ nights, then 10% tax.
- **Export** a text receipt for one reservation, or a full report with revenue per room type.
- **Input validation** for dates, email, phone numbers and prices, with clear error messages instead of crashes.
- **Responsive GUI**: database work runs on a background thread, so the window never freezes.

## Technologies

| Area | Used |
|---|---|
| Language | Java 21+ |
| GUI | Swing (`JFrame`, `JTable`, `CardLayout`) |
| Database | SQLite via [sqlite-jdbc](https://github.com/xerial/sqlite-jdbc) 3.54.1.0 |
| Concurrency | `java.util.concurrent` (single-thread executor) |
| Other | Streams, records, `java.time` |

## Rooms and pricing

On first start the database is created automatically and filled with 10 rooms of each type:

| Type | Rooms | Rate / night | Amenities |
|---|---|---|---|
| Standard | 101–110 | $65 | 1 double bed, Wi-Fi, TV |
| Deluxe | 201–210 | $110 | King bed, balcony, minibar, Wi-Fi, TV |
| Suite | 301–310 | $220 | Bedroom + living room, jacuzzi, minibar, breakfast |

```
total = (nights × rate − long-stay discount) × 1.10
```

A stay of 7 nights or more gets 10% off before tax. The result is rounded to 2 decimals.
Two stays overlap only if each starts before the other ends, so a guest can check in on the day another checks out.

## Architecture

The code is split into layers. Each layer only talks to the one below it.

| Package | Responsibility |
|---|---|
| `ui` | Swing windows and panels (`MainFrame`, `RoomsPanel`, `ReservationsPanel`, `CustomersPanel`), plus the entry points `Main` and `ConsoleMain` |
| `service` | Business rules: availability, pricing, create / modify / cancel, reports, notifications |
| `dao` | Database access (`DatabaseManager`, `RoomDao`, `CustomerDao`, `ReservationDao`) |
| `model` | Domain classes: rooms, customer, reservation, factory and builder |
| `exception` | Custom checked exceptions |
| `util` | Validation, date helper, input helper, background task runner |

## Object-oriented design

- **Inheritance and polymorphism**: `Room` is abstract; `StandardRoom`, `DeluxeRoom` and `Suite` override `getType()` and `getAmenities()`.
- **Factory** (`RoomFactory`): turns a type string read from the database into the right `Room` subclass.
- **Builder** (`ReservationBuilder`): builds a `Reservation` step by step and checks that required parts are set.
- **Singleton** (`DatabaseManager`): one shared database connection for all DAOs.
- **Strategy** (`PricingStrategy`): `NoDiscountPricing` and `LongStayPricing` can be swapped inside `PriceCalculator`.
- **Observer** (`ReservationListener`): `ReservationService` notifies listeners on create / modify / cancel. The reservations panel refreshes itself this way, and `ConsoleNotifier` prints messages in the console version.
- **Encapsulation**: private fields with getters and setters in the model classes.

## Project structure

```
Hotel-Reservation-System/
├── src/
│   ├── dao/         DatabaseManager, RoomDao, CustomerDao, ReservationDao
│   ├── exception/   RoomNotAvailableException, CustomerNotFoundException, InvalidDateRangeException
│   ├── model/       Room, StandardRoom, DeluxeRoom, Suite, RoomFactory,
│   │                Customer, Reservation, ReservationBuilder
│   ├── service/     ReservationService, CustomerService, ReportService,
│   │                PriceCalculator, PricingStrategy, NoDiscountPricing,
│   │                LongStayPricing, ReservationListener, ConsoleNotifier
│   ├── ui/          Main, MainFrame, RoomsPanel, ReservationsPanel, CustomersPanel,
│   │                GuiUtil, TableLookup, Refreshable, ConsoleMain
│   └── util/        Validator, DateUtil, InputHelper, BackgroundTask
├── docs/screenshots/
├── libs/            sqlite-jdbc jar (you add this, see below)
├── hotel.db         created automatically on first run
└── README.md
```

## Getting started

### Run in VS Code

1. Install JDK 21 or newer and the **Extension Pack for Java** in VS Code.
2. Create a `libs` folder at the project root and save the [SQLite JDBC 3.54.1.0](https://repo.maven.apache.org/maven2/org/xerial/sqlite-jdbc/3.54.1.0/sqlite-jdbc-3.54.1.0.jar) jar there. Jar files are git-ignored, so each person has to download it once.
3. Open the project folder in VS Code. Open `src/ui/Main.java` and click **Run Java** in the upper-right corner, or press **Ctrl+F5**. You can also pick the **Hotel Reservation System** launch configuration.

### Run from the command line

```bash
mkdir -p out
javac -cp "libs/*" -d out $(find src -name "*.java")
java -cp "out:libs/*" ui.Main          # on Windows use ";" instead of ":"
```

Run it from the project root: the database path is relative (`hotel.db`), so the file is created in the folder you start from.

### Console version

The original menu-based interface is kept as a backup. Start `ui.ConsoleMain` instead of `ui.Main` to use it (search, book, modify, cancel, customers, receipt and report export).

## Using the app

| Tab | What you can do |
|---|---|
| **Rooms** | Enter dates (and optionally type and max price), press **Search**, select a room and press **Reserve selected room** |
| **Reservations** | **Modify dates**, **Cancel reservation**, **Export receipt**, **Export full report** |
| **Customers** | **Add customer**, **Edit**, **Delete**, **Booking history** |

Exports are written to text files such as `receipt_1.txt` and `report.txt`.

## Error handling

Business problems are reported with custom exceptions, shown to the user as messages:

| Exception | When it is thrown |
|---|---|
| `InvalidDateRangeException` | Dates are missing, check-in is in the past, or check-out is not after check-in |
| `RoomNotAvailableException` | The room does not exist or is already booked for those dates |
| `CustomerNotFoundException` | No customer with the given ID |

`Validator` also rejects blank names, malformed emails, phone numbers that are not 7–15 digits (optional leading `+`) and invalid price filters. Database and file errors (`SQLException`, `IOException`) are caught in the UI layer.

## Database

SQLite file `hotel.db` with three tables: `room`, `customer` and `reservation` (reservations reference a room and a customer). Missing tables and rooms are created on startup, so deleting `hotel.db` gives you a fresh database.

## Team

| Member | Contribution |
|---|---|
| Irina | Model classes, `RoomFactory`, `ReservationBuilder` |
| Parizod | `DatabaseManager`, DAO layer |
| Sug'diyona | Swing GUI (`ui` package), `InputHelper` |
| Shahina | Services, exceptions, `BackgroundTask`, validation |

## References

- Course lab materials
- [SQLite JDBC driver](https://github.com/xerial/sqlite-jdbc)
