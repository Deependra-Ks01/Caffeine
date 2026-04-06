package com.coffeestore;

import com.coffeestore.service.CoffeeStoreService;
import com.coffeestore.storage.FileDatabase;
import com.coffeestore.ui.CoffeeStoreFrame;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        String mongoUri = System.getenv().getOrDefault("MONGODB_URI", "mongodb://localhost:27017");
        String mongoDatabaseName = System.getenv().getOrDefault("MONGODB_DATABASE", "coffee_store");

        FileDatabase database = new FileDatabase(mongoUri, mongoDatabaseName);
        Runtime.getRuntime().addShutdownHook(new Thread(database::close));
        CoffeeStoreService service = new CoffeeStoreService(database);

        SwingUtilities.invokeLater(() -> {
            CoffeeStoreFrame frame = new CoffeeStoreFrame(service);
            frame.setVisible(true);
        });
    }
}
