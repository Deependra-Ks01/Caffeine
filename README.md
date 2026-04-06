# Coffee Store Java Project

A complete Java 17 desktop application (Swing UI) for managing a coffee store with MongoDB-backed persistent storage.

## Features
- Product management with owner-only product creation
- Customer management (add, list, update, delete)
- Order creation for registered customers only
- Stock validation and automatic stock reduction
- Payment method selection (`CASH`, `CARD`, `UPI`, `WALLET`)
- Visual sales report with payment mix and top-selling products
- Graphical interface with tabs for Products, Customers, Orders, and Reports
- Dedicated `Customer Buy` tab for registered-customer checkout
- `Reset To Default` button to clear all data and reload default seed data
- Persistent data storage using a local MongoDB database

## Project Structure
- `src/main/java/com/coffeestore/Main.java` - application entry point
- `src/main/java/com/coffeestore/ui/CoffeeStoreFrame.java` - Swing desktop UI
- `src/main/java/com/coffeestore/service/CoffeeStoreService.java` - business logic
- `src/main/java/com/coffeestore/model/*` - domain models
- `src/main/java/com/coffeestore/storage/*` - MongoDB-backed storage

## Requirements
- Java 17+
- Maven 3.8+
- A local MongoDB server running, for example on `mongodb://localhost:27017`

## Run
```bash
mvn compile
mvn exec:java
```

By default, the app connects to:

- `MONGODB_URI=mongodb://localhost:27017`
- `MONGODB_DATABASE=coffee_store`
- `STORE_OWNER_PIN=1234`

You can override these with environment variables before running the app.

## Build JAR
```bash
mvn package
```

## Notes
- The app preloads a default menu and a default customer on first run.
- Only registered customers can place orders and use checkout.
- Adding a new product requires the store owner PIN.
- Data is saved to MongoDB after each write operation.
- You can inspect the `coffee_store` database in MongoDB Compass while the app is running.
