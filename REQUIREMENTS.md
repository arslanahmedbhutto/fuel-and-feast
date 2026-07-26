# Requirements — Fuel & Feast

## 1. Software Requirements

| Requirement | Version / Notes |
|---|---|
| JDK (Java Development Kit) | 11 or later (uses `String.repeat`, `Files.writeString`, `java.time`) |
| IDE | IntelliJ IDEA (Community or Ultimate) — project ships with an `.iml` module file |
| Build tool | None — plain `javac`/IDE build, no Maven/Gradle |
| GUI toolkit | Java Swing (`javax.swing`, `java.awt`) — included in the JDK, no extra install |
| External libraries | **None.** Uses only the Java Standard Library |
| OS | Windows, macOS, or Linux — anything with a JDK and a display (Swing requires a GUI environment) |

## 2. How to Run

### Option A — IntelliJ IDEA
1. Open the `FuelAndFeast` folder as a project.
2. Confirm `src/` is marked as the Sources Root (auto-detected via `FuelAndFeast.iml`).
3. Run `Main.java` (or `gui/MainDashboard.java`).

### Option B — Command line
```bash
cd src
javac -d ../out $(find . -name "*.java")   # Linux/macOS
javac -d ../out Main.java gui/*.java logic/*.java model/*.java util/*.java exception/*.java  # Windows PowerShell
java -cp ../out Main
```
Run the compiled classes from the `src/` working directory so `images/logo.png` resolves correctly, and keep the project root one level above `src/` so `receipts/` and `exports/` are created next to the project (see [FileUtil.java](src/util/FileUtil.java)).

## 3. Functional Requirements

- **Authentication** — a landing screen lets a user continue as a Customer (name only) or log in as Admin (password-protected).
- **Fuel Station module**
  - Sell fuel by type (Petrol, Diesel, Hi-Octane) and litres; deduct from tank level.
  - Block a sale and raise `InsufficientStockException` when requested litres exceed the tank level.
  - Admin can refill tanks; a low-fuel alert triggers under 10% capacity.
  - Generate and print/save a fuel receipt.
- **Tuck Shop module**
  - Browse inventory (snacks/beverages) with live stock counts.
  - Sell items with quantity validation against stock; admin can restock.
  - Build a running bill and generate a receipt.
- **Restaurant module**
  - Browse a menu of dishes with availability and category.
  - Place orders (auto-numbered), track status `PENDING → READY → DELIVERED`.
  - Admin can view active orders and mark them ready.
- **Receipts & exports**
  - Every sale can be saved as a `.txt` receipt under `receipts/`.
  - Transaction history can be exported as `.csv` under `exports/`.
- **Admin dashboard** — live sales summary (transaction counts + revenue) across all three modules.

## 4. Non-Functional Requirements

- **Usability** — single-window app using `CardLayout` to switch screens without opening new windows.
- **Data integrity** — all mutations go through validated setters/business methods on encapsulated model classes; no field is public.
- **Extensibility** — new service units can be added by extending the abstract `ServiceUnit` class and implementing `IReceiptPrintable`.
- **Persistence** — file-based only (`receipts/`, `exports/`); no database dependency, so the app runs anywhere a JDK is available.

## 5. OOP Concepts Demonstrated

| Concept | Where |
|---|---|
| Encapsulation | [model/FuelItem.java](src/model/FuelItem.java), [model/ShopItem.java](src/model/ShopItem.java), [model/MenuItem.java](src/model/MenuItem.java), [model/Order.java](src/model/Order.java) |
| Abstraction | [logic/ServiceUnit.java](src/logic/ServiceUnit.java) (abstract class) |
| Interface contract | [logic/IReceiptPrintable.java](src/logic/IReceiptPrintable.java) |
| Inheritance | [logic/FuelStation.java](src/logic/FuelStation.java), [logic/TuckShop.java](src/logic/TuckShop.java), [logic/Restaurant.java](src/logic/Restaurant.java) extend `ServiceUnit` |
| Custom exceptions | [exception/InsufficientStockException.java](src/exception/InsufficientStockException.java) extends `RuntimeException` |
| Composition / object references | `Order` holds a reference to a `MenuItem`; `MainDashboard` owns one instance of each logic class |
