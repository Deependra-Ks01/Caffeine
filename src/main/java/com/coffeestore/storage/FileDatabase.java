package com.coffeestore.storage;

import java.io.IOException;
import java.io.InvalidClassException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class FileDatabase {
    private final Path dbFile;

    public FileDatabase(Path dbFile) {
        this.dbFile = dbFile;
    }

    public CoffeeStoreData load() {
        if (!Files.exists(dbFile)) {
            return new CoffeeStoreData();
        }

        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(dbFile))) {
            Object object = in.readObject();
            if (object instanceof CoffeeStoreData data) {
                return data;
            }
            throw new IllegalStateException("Unsupported database file format");
        } catch (InvalidClassException e) {
            backupIncompatibleFile();
            return new CoffeeStoreData();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to load data from " + dbFile, e);
        }
    }

    public void save(CoffeeStoreData data) {
        try {
            if (dbFile.getParent() != null) {
                Files.createDirectories(dbFile.getParent());
            }
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(dbFile))) {
                out.writeObject(data);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to save data to " + dbFile, e);
        }
    }

    private void backupIncompatibleFile() {
        try {
            String backupName = dbFile.getFileName() + ".incompatible-" + System.currentTimeMillis() + ".bak";
            Path backupPath = dbFile.resolveSibling(backupName);
            Files.move(dbFile, backupPath, StandardCopyOption.REPLACE_EXISTING);
            System.err.println("Incompatible database moved to: " + backupPath);
        } catch (IOException ignored) {
            // If backup fails, app will still continue with fresh default data.
        }
    }
}
