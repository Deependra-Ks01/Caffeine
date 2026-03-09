# Coffee Store Java Project

A complete Java 17 desktop application (Swing UI) for managing a coffee store with persistent storage.

## Features
- Product management (add, list, update, delete)
- Customer management (add, list, update, delete)
- Order creation with multiple items
- Stock validation and automatic stock reduction
- Payment method selection (`CASH`, `CARD`, `UPI`, `WALLET`)
- Sales report (orders, items sold, revenue, average order value)
- Graphical interface with tabs for Products, Customers, Orders, and Reports
- Dedicated `Customer Buy` tab for customer checkout (profile + cart + payment)
- `Reset To Default` button to clear all data and reload default seed data
- Persistent data storage using Java serialization (`data/coffee-store.db`)

## Project Structure
- `src/main/java/com/coffeestore/Main.java` - application entry point
- `src/main/java/com/coffeestore/ui/CoffeeStoreFrame.java` - Swing desktop UI
- `src/main/java/com/coffeestore/service/CoffeeStoreService.java` - business logic
- `src/main/java/com/coffeestore/model/*` - domain models
- `src/main/java/com/coffeestore/storage/*` - file-based database

## Requirements
- Java 17+
- Maven 3.8+

## Run
```bash
mvn compile
mvn exec:java
```

## Build JAR
```bash
mvn package
```

## Notes
- The app preloads a default menu and a default customer on first run.
- Data is saved after each write operation.
