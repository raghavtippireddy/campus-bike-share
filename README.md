# Campus Bike Share

A Java Swing desktop app for managing a campus bike fleet. Staff can add, view, update, and delete bikes, and see where each one is parked, what it costs per hour, and whether it is available. Everything is saved to a CSV file, so the data is still there the next time the app opens.

![Campus Bike Share main window](docs/screenshot.png)

## Features

- Create, read, update, and delete bikes, with 6 data fields each: id, tag, model, location, hourly rate, and availability
- Ids assigned automatically by the app
- Input validation that rejects blank fields, non-numeric rates, and negative rates, and keeps what the user typed
- CSV file storage that persists between sessions
- Clear error messages when the data file is unreadable or damaged; a missing file is created automatically
- Confirmation before deleting a bike
- 10 sample bikes loaded on first run

## Architecture

The app follows the Model-View-Controller pattern, with 8 classes and 1 interface.

| Package | Class | Role |
|---|---|---|
| `bikeshare` | `Main` | Connects the storage, window, and controller, then opens the app |
| `bikeshare` | `ConsoleMain` | Console demo of the same operations, using in-memory storage |
| `bikeshare.model` | `Item` | One bike; its setters enforce the validation rules |
| `bikeshare.model` | `ItemRepository` | Interface that defines what any storage must do |
| `bikeshare.model` | `PersistentItemRepository` | Stores bikes in `bikes.csv` |
| `bikeshare.model` | `InMemoryItemRepository` | Stores bikes in a list, for running without a file |
| `bikeshare.view` | `ItemView` | The window: table, form, buttons, and status line |
| `bikeshare.view` | `ItemTableModel` | Supplies bike data to the table |
| `bikeshare.controller` | `ItemController` | Handles button clicks and connects the view to the storage |

The controller depends only on the `ItemRepository` interface, so switching storage means changing one line in `Main`.

## Running it

Requires Java 17 or newer. From the project folder:

```bash
javac -d out $(find src -name "*.java")
java -cp out bikeshare.Main
```

On Windows, open the project in an IDE such as IntelliJ IDEA or NetBeans and run `bikeshare.Main`.

To run the console demo instead:

```bash
java -cp out bikeshare.ConsoleMain
```

The app reads and writes `bikes.csv` in the folder it is run from.

## Known limits

- Commas are not allowed in the tag, model, or location, because they separate values in the CSV file.
- If every bike is deleted, the sample bikes are added again the next time the app starts.
- Deleting the bike with the highest id means the next new bike reuses that id.
- Only one copy of the app should be open at a time, since both would write to the same file.
- Renting and returning bikes is not implemented.

## Team

Two-person team project for CNIT 25501 (Object-Oriented Programming) at Purdue University, Fall 2026: Raghav Tippireddy and Daniel Barretto.
