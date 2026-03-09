package com.coffeestore;

import com.coffeestore.service.CoffeeStoreService;
import com.coffeestore.storage.FileDatabase;
import com.coffeestore.ui.CoffeeStoreFrame;

import javax.swing.SwingUtilities;
import java.nio.file.Path;

public class Main {
    public static void main(String[] args) {
        Path dbPath = Path.of("data", "coffee-store.db");
        FileDatabase database = new FileDatabase(dbPath);
        CoffeeStoreService service = new CoffeeStoreService(database);

        SwingUtilities.invokeLater(() -> {
            CoffeeStoreFrame frame = new CoffeeStoreFrame(service);
            frame.setVisible(true);
        });
    }
}
