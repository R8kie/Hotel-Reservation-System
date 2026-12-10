# Hotel Reservation System

A Java desktop app for running a small hotel: you can look up free rooms, book them for customers, change or cancel bookings, and export receipts and reports. It has a Swing interface and keeps everything in a local SQLite database. We built it as a group project for our Java Programming course.

<!-- Add screenshots to docs/screenshots/ and link them here, e.g. ![Rooms](docs/screenshots/rooms.png) -->

## What it does

- Searches for rooms that are free for your whole stay. You can narrow results by room type and maximum price per night.
- Books a room for a customer straight from the search results.
- Lets you change the dates of a booking or cancel it. The price is recalculated when dates change, and the app refuses dates that clash with another booking.
- Keeps a customer list where you can add, edit and delete people and see their booking history. A customer who still has active bookings can't be deleted.
- Works out prices for you: nights times the nightly rate, 10% off for stays of 7 nights or longer, then 10% tax.
- Exports a text receipt for a single reservation, or a full report with revenue per room type.
- Checks input (dates, emails, phone numbers, prices) and shows a clear message instead of crashing.
- Does its database work on a background thread, so the window doesn't freeze.

## Built with

- Java 21 or newer
- Swing for the interface
- SQLite through [sqlite-jdbc](https://github.com/xerial/sqlite-jdbc) 3.54.1.0
- `java.util.concurrent` for the background thread

## Rooms and prices

The first time you start the app, it creates the database and adds 10 rooms of each type:

| Type | Room numbers | Per night | What's included |
|---|---|---|---|
| Standard | 101–110 | $65 | Double bed, Wi-Fi, TV |
| Deluxe | 201–210 | $110 | King bed, balcony, minibar, Wi-Fi, TV |
| Suite | 301–310 | $220 | Bedroom and living room, jacuzzi, minibar, breakfast |

```
total = (nights × rate − long-stay discount) × 1.10
```

Two stays count as overlapping only if each one starts before the other ends. That means a guest can check in on the same day another guest checks out.

## How the code is organized

The code is split into layers, and each layer only talks to the one below it.

| Package | What it's for |
|---|---|
| `ui` | The Swing window and its panels, plus the two entry points (`Main` and `ConsoleMain`) |
| `service` | The business rules: availability, pricing, booking, reports, notifications |
| `dao` | Everything that talks to the database |
| `model` | Rooms, customers and reservations, plus the factory and builder |
| `exception` | Our own exceptions |
| `util` | Validation, date helpers, input helpers and the background task runner |

### Object-oriented design and patterns

- **Inheritance and polymorphism:** `Room` is an abstract class. `StandardRoom`, `DeluxeRoom` and `Suite` each describe themselves in their own way.
- **Factory:** `RoomFactory` turns a type name from the database (like `"DELUXE"`) into the right room object.
- **Builder:** `ReservationBuilder` assembles a reservation step by step and complains if something required is missing.
- **Singleton:** `DatabaseManager` makes sure the whole program shares one database connection.
- **Strategy:** discounts are pluggable. `PriceCalculator` takes a `PricingStrategy`, and we have `NoDiscountPricing` and `LongStayPricing`.
- **Observer:** `ReservationService` tells its listeners whenever a booking is created, changed or cancelled. That's how the reservations table refreshes itself, and how the console version prints its messages.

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
├── libs/            the sqlite-jdbc jar (you add this, see below)
├── hotel.db         created automatically on first run
└── README.md
```

## Running it

### In VS Code

1. Install JDK 21 or newer and the **Extension Pack for Java**.
2. Create a `libs` folder in the project root and put the [SQLite JDBC 3.54.1.0](https://repo.maven.apache.org/maven2/org/xerial/sqlite-jdbc/3.54.1.0/sqlite-jdbc-3.54.1.0.jar) jar in it. Jar files are git-ignored, so everyone has to download it once.
3. Open the project folder, open `src/ui/Main.java`, and click **Run Java** in the top-right corner (or press **Ctrl+F5**). The **Hotel Reservation System** launch configuration works too.

### From the command line

```bash
mkdir -p out
javac -cp "libs/*" -d out $(find src -name "*.java")
java -cp "out:libs/*" ui.Main      # on Windows, use ";" instead of ":"
```

Start it from the project root. The database path is relative, so `hotel.db` gets created in whatever folder you run it from.

### Console version

We kept our original text-menu interface as a backup. Run `ui.ConsoleMain` instead of `ui.Main` to use it.

## Using the app

The sidebar has three tabs:

- **Rooms:** enter your dates (and optionally a room type and max price), press **Search**, pick a room and press **Reserve selected room**.
- **Reservations:** select a booking, then use **Modify dates**, **Cancel reservation**, **Export receipt** or **Export full report**.
- **Customers:** **Add customer**, **Edit**, **Delete**, or open a customer's **Booking history**.

Exports are saved as plain text files like `receipt_1.txt` and `report.txt`.

## Error handling

Problems with the booking itself are reported through three custom exceptions, and the user sees them as plain messages:

- `InvalidDateRangeException`: dates are missing, check-in is in the past, or check-out isn't after check-in.
- `RoomNotAvailableException`: the room doesn't exist or is already booked for those dates.
- `CustomerNotFoundException`: there's no customer with that ID.

`Validator` also catches blank names, badly formed emails, phone numbers that aren't 7–15 digits (with an optional leading `+`), and invalid price filters. Database and file errors are caught in the UI layer.

## Database

The app uses a SQLite file, `hotel.db`, with three tables: `room`, `customer` and `reservation`. Anything missing is created at startup, so if you ever want a clean slate, just delete `hotel.db`.

## Team

| Member | Worked on |
|---|---|
| Irina | Model classes, `RoomFactory`, `ReservationBuilder` |
| Parizod | `DatabaseManager`, DAO layer |
| Sug'diyona | Swing GUI (`ui` package), `InputHelper` |
| Shahina | Services, exceptions, `BackgroundTask`, validation |

## References

- Course lab materials
- [SQLite JDBC driver](https://github.com/xerial/sqlite-jdbc)
