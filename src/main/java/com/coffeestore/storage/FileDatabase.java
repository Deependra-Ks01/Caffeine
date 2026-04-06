package com.coffeestore.storage;

import com.coffeestore.model.Customer;
import com.coffeestore.model.Order;
import com.coffeestore.model.OrderItem;
import com.coffeestore.model.PaymentMethod;
import com.coffeestore.model.Product;
import com.mongodb.ConnectionString;
import com.mongodb.MongoException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

import java.util.ArrayList;
import java.util.List;

public class FileDatabase implements AutoCloseable {
    private static final String PRODUCTS_COLLECTION = "products";
    private static final String CUSTOMERS_COLLECTION = "customers";
    private static final String ORDERS_COLLECTION = "orders";
    private static final String METADATA_COLLECTION = "metadata";
    private static final String COUNTERS_DOCUMENT_ID = "counters";

    private final MongoClient client;
    private final MongoDatabase database;

    public FileDatabase(String connectionString, String databaseName) {
        try {
            this.client = MongoClients.create(new ConnectionString(connectionString));
            this.database = client.getDatabase(databaseName);
            this.database.runCommand(new Document("ping", 1));
        } catch (MongoException e) {
            throw new RuntimeException(
                    "Failed to connect to MongoDB. Check that your local server is running and Compass can connect.",
                    e
            );
        }
    }

    public CoffeeStoreData load() {
        try {
            CoffeeStoreData data = new CoffeeStoreData();

            for (Document doc : products().find()) {
                Product product = new Product(
                        doc.getInteger("_id"),
                        doc.getString("name"),
                        doc.getString("category"),
                        doc.getDouble("price"),
                        doc.getInteger("stock")
                );
                data.getProducts().put(product.getId(), product);
            }

            for (Document doc : customers().find()) {
                Customer customer = new Customer(
                        doc.getInteger("_id"),
                        doc.getString("name"),
                        doc.getString("phone"),
                        doc.getString("email")
                );
                data.getCustomers().put(customer.getId(), customer);
            }

            for (Document doc : orders().find()) {
                Order order = new Order(
                        doc.getInteger("_id"),
                        doc.getInteger("customerId"),
                        doc.getString("customerName"),
                        java.time.LocalDateTime.parse(doc.getString("createdAt")),
                        PaymentMethod.valueOf(doc.getString("paymentMethod"))
                );

                List<Document> itemDocs = doc.getList("items", Document.class, List.of());
                for (Document itemDoc : itemDocs) {
                    order.addItem(new OrderItem(
                            itemDoc.getInteger("productId"),
                            itemDoc.getString("productName"),
                            itemDoc.getInteger("quantity"),
                            itemDoc.getDouble("unitPrice")
                    ));
                }

                data.getOrders().put(order.getId(), order);
            }

            Document counters = metadata().find(new Document("_id", COUNTERS_DOCUMENT_ID)).first();
            if (counters != null) {
                data.setNextProductId(counters.getInteger("nextProductId", 1));
                data.setNextCustomerId(counters.getInteger("nextCustomerId", 1));
                data.setNextOrderId(counters.getInteger("nextOrderId", 1));
            }

            return data;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load data from MongoDB", e);
        }
    }

    public void save(CoffeeStoreData data) {
        try {
            products().deleteMany(new Document());
            customers().deleteMany(new Document());
            orders().deleteMany(new Document());

            List<Document> productDocs = new ArrayList<>();
            for (Product product : data.getProducts().values()) {
                productDocs.add(new Document("_id", product.getId())
                        .append("name", product.getName())
                        .append("category", product.getCategory())
                        .append("price", product.getPrice())
                        .append("stock", product.getStock()));
            }
            if (!productDocs.isEmpty()) {
                products().insertMany(productDocs);
            }

            List<Document> customerDocs = new ArrayList<>();
            for (Customer customer : data.getCustomers().values()) {
                customerDocs.add(new Document("_id", customer.getId())
                        .append("name", customer.getName())
                        .append("phone", customer.getPhone())
                        .append("email", customer.getEmail()));
            }
            if (!customerDocs.isEmpty()) {
                customers().insertMany(customerDocs);
            }

            List<Document> orderDocs = new ArrayList<>();
            for (Order order : data.getOrders().values()) {
                List<Document> itemDocs = new ArrayList<>();
                for (OrderItem item : order.getItems()) {
                    itemDocs.add(new Document("productId", item.getProductId())
                            .append("productName", item.getProductName())
                            .append("quantity", item.getQuantity())
                            .append("unitPrice", item.getUnitPrice()));
                }

                orderDocs.add(new Document("_id", order.getId())
                        .append("customerId", order.getCustomerId())
                        .append("customerName", order.getCustomerName())
                        .append("createdAt", order.getCreatedAt().toString())
                        .append("paymentMethod", order.getPaymentMethod().name())
                        .append("items", itemDocs));
            }
            if (!orderDocs.isEmpty()) {
                orders().insertMany(orderDocs);
            }

            metadata().replaceOne(
                    new Document("_id", COUNTERS_DOCUMENT_ID),
                    new Document("_id", COUNTERS_DOCUMENT_ID)
                            .append("nextProductId", peekNextProductId(data))
                            .append("nextCustomerId", peekNextCustomerId(data))
                            .append("nextOrderId", peekNextOrderId(data)),
                    new com.mongodb.client.model.ReplaceOptions().upsert(true)
            );
        } catch (Exception e) {
            throw new RuntimeException("Failed to save data to MongoDB", e);
        }
    }

    private int peekNextProductId(CoffeeStoreData data) {
        return data.getProducts().keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
    }

    private int peekNextCustomerId(CoffeeStoreData data) {
        return data.getCustomers().keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
    }

    private int peekNextOrderId(CoffeeStoreData data) {
        return data.getOrders().keySet().stream().mapToInt(Integer::intValue).max().orElse(0) + 1;
    }

    private MongoCollection<Document> products() {
        return database.getCollection(PRODUCTS_COLLECTION);
    }

    private MongoCollection<Document> customers() {
        return database.getCollection(CUSTOMERS_COLLECTION);
    }

    private MongoCollection<Document> orders() {
        return database.getCollection(ORDERS_COLLECTION);
    }

    private MongoCollection<Document> metadata() {
        return database.getCollection(METADATA_COLLECTION);
    }

    @Override
    public void close() {
        client.close();
    }
}
