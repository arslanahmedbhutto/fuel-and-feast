# ⛽ Fuel & Feast — Service Station Management System

**Java OOP + Swing GUI Project**
By Arslan Ahmed Bhutto

A desktop management system for a fuel station that also runs a tuck shop and a restaurant —
built to demonstrate core Object-Oriented Programming concepts (encapsulation, abstraction,
inheritance, interfaces, custom exceptions) through a real Swing GUI application, not just
console output.

---

## 📸 Screenshots

| Home Screen | Fuel Station |
|---|---|
| ![Home Screen](output%20screen/HomeScreen.png) | ![Fuel Station](output%20screen/FuelStation%20Screen.png) |

| Tuck Shop | Restaurant |
|---|---|
| ![Tuck Shop](output%20screen/TuckShop%20Screen.png) | ![Restaurant](output%20screen/Restaurant%20Screen.png) |

---

## ✨ Features

- **Two entry points** — Customer flow (name only) and password-protected Admin flow.
- **Fuel Station** — sell Petrol / Diesel / Hi-Octane by litres, live tank levels, low-fuel
  alerts (<10%), admin tank refills.
- **Tuck Shop** — browse snacks/beverages, quantity-checked sales, running bill, admin restock.
- **Restaurant** — menu browsing, order placement with auto-incrementing IDs, order status
  lifecycle (`PENDING → READY → DELIVERED`).
- **Receipts & exports** — every sale can be saved as a `.txt` receipt (`receipts/`) and
  transaction history exported to `.csv` (`exports/`).
- **Admin dashboard** — live revenue and transaction-count summary across all three modules.
- **Stock-safe by design** — selling more than what's available throws a custom
  `InsufficientStockException` instead of corrupting inventory data.

## 🧱 Architecture

```
src/
├── model/     FuelItem, ShopItem, MenuItem, Order        — encapsulated data holders
├── logic/     IReceiptPrintable, ServiceUnit (abstract),  — business rules
│              FuelStation, TuckShop, Restaurant
├── exception/ InsufficientStockException                  — custom RuntimeException
├── util/      Transaction, FileUtil                        — logging, receipts, CSV export
├── gui/       MainDashboard, LoginPanel, HomePanel,        — Swing screens (CardLayout)
│              AdminHomePanel, FuelPanel, ShopPanel, RestPanel,
│              UserFuelPanel, UserShopPanel, UserRestPanel
├── Main.java       — application entry point
└── ModelTest.java  — standalone console test for the model/util layer
```

`FuelStation`, `TuckShop`, and `Restaurant` all extend the abstract class `ServiceUnit` and
implement `IReceiptPrintable`, sharing revenue tracking and transaction logging while each
owning its own inventory and sale logic.

See [REQUIREMENTS.md](REQUIREMENTS.md) for the full requirements specification (software
prerequisites, functional/non-functional requirements, and a map of OOP concepts to source
files).

## ▶️ Quick Start

**Requirements:** JDK 11+ (no external libraries — pure Java Swing). Full details in
[REQUIREMENTS.md](REQUIREMENTS.md).

1. Open the `FuelAndFeast` folder in IntelliJ IDEA (or any IDE) — `src/` is the Sources Root.
2. Run [`Main.java`](src/Main.java) to launch the GUI.
3. On the login screen, continue as **Customer** or log in as **Admin** (password: `admin123`,
   set in [`LoginPanel.java`](src/gui/LoginPanel.java)).

Prefer the command line? See the exact `javac`/`java` commands in
[REQUIREMENTS.md](REQUIREMENTS.md#2-how-to-run).

## 🗂 Data Files

- `receipts/` — plain-text receipts saved per sale (created automatically at runtime).
- `exports/` — CSV exports of transaction history (created automatically at runtime).

Both folders are populated at runtime and are git-ignored so the repo stays free of
generated/test data.
