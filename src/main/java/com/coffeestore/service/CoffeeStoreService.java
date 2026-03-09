package com.coffeestore.service;

import com.coffeestore.model.Customer;
import com.coffeestore.model.Order;
import com.coffeestore.model.OrderItem;
import com.coffeestore.model.PaymentMethod;
import com.coffeestore.model.Product;
import com.coffeestore.storage.CoffeeStoreData;
import com.coffeestore.storage.FileDatabase;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class CoffeeStoreService {
    private final FileDatabase database;
    private final CoffeeStoreData data;

    public CoffeeStoreService(FileDatabase database) {
        this.database = database;
        this.data = database.load();
        bootstrapDefaults();
    }

    private void bootstrapDefaults() {
        if (data.getProducts().isEmpty()) {
            addProduct("Espresso", "Coffee", 3.50, 100);
            addProduct("Cappuccino", "Coffee", 4.50, 80);
            addProduct("Latte", "Coffee", 4.90, 70);
            addProduct("Mocha", "Coffee", 5.20, 60);
            addProduct("Blueberry Muffin", "Bakery", 2.80, 50);
        }

        if (data.getCustomers().isEmpty()) {
            addCustomer("Walk-in Customer", "N/A", "walkin@store.local");
        }
    }

    public Product addProduct(String name, String category, double price, int stock) {
        validateText(name, "Product name");
        validateText(category, "Category");
        validatePrice(price);
        validateStock(stock);

        Product product = new Product(data.getNextProductId(), name.trim(), category.trim(), price, stock);
        data.getProducts().put(product.getId(), product);
        save();
        return product;
    }

    public Product updateProduct(int id, String name, String category, double price, int stock) {
        Product existing = requireProduct(id);
        validateText(name, "Product name");
        validateText(category, "Category");
        validatePrice(price);
        validateStock(stock);

        existing.setName(name.trim());
        existing.setCategory(category.trim());
        existing.setPrice(price);
        existing.setStock(stock);
        save();
        return existing;
    }

    public void deleteProduct(int id) {
        if (data.getProducts().remove(id) == null) {
            throw new IllegalArgumentException("Product not found: " + id);
        }
        save();
    }

    public List<Product> listProducts() {
        return data.getProducts().values().stream()
                .sorted(Comparator.comparingInt(Product::getId))
                .toList();
    }

    public Customer addCustomer(String name, String phone, String email) {
        validateText(name, "Customer name");
        validateText(phone, "Phone");
        validateText(email, "Email");

        Customer customer = new Customer(data.getNextCustomerId(), name.trim(), phone.trim(), email.trim());
        data.getCustomers().put(customer.getId(), customer);
        save();
        return customer;
    }

    public Customer updateCustomer(int id, String name, String phone, String email) {
        Customer customer = requireCustomer(id);
        validateText(name, "Customer name");
        validateText(phone, "Phone");
        validateText(email, "Email");

        customer.setName(name.trim());
        customer.setPhone(phone.trim());
        customer.setEmail(email.trim());
        save();
        return customer;
    }

    public void deleteCustomer(int id) {
        if (data.getCustomers().remove(id) == null) {
            throw new IllegalArgumentException("Customer not found: " + id);
        }
        save();
    }

    public List<Customer> listCustomers() {
        return data.getCustomers().values().stream()
                .sorted(Comparator.comparingInt(Customer::getId))
                .toList();
    }

    public Customer findOrCreateCustomer(String name, String phone, String email) {
        validateText(name, "Customer name");
        validateText(phone, "Phone");
        validateText(email, "Email");

        String normalizedPhone = phone.trim();
        for (Customer existing : data.getCustomers().values()) {
            if (existing.getPhone().equalsIgnoreCase(normalizedPhone)) {
                existing.setName(name.trim());
                existing.setEmail(email.trim());
                save();
                return existing;
            }
        }

        return addCustomer(name, phone, email);
    }

    public Order customerBuy(String customerName,
                             String customerPhone,
                             String customerEmail,
                             PaymentMethod paymentMethod,
                             Map<Integer, Integer> productQuantities) {
        Customer customer = findOrCreateCustomer(customerName, customerPhone, customerEmail);
        return placeOrder(customer.getId(), paymentMethod, productQuantities);
    }

    public Order placeOrder(int customerId, PaymentMethod paymentMethod, Map<Integer, Integer> productQuantities) {
        Customer customer = requireCustomer(customerId);
        if (productQuantities == null || productQuantities.isEmpty()) {
            throw new IllegalArgumentException("Order must include at least one item");
        }

        Order order = new Order(
                data.getNextOrderId(),
                customer.getId(),
                customer.getName(),
                LocalDateTime.now(),
                paymentMethod
        );

        for (Map.Entry<Integer, Integer> entry : productQuantities.entrySet()) {
            int productId = entry.getKey();
            int quantity = entry.getValue();
            if (quantity <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than 0 for product " + productId);
            }

            Product product = requireProduct(productId);
            if (product.getStock() < quantity) {
                throw new IllegalArgumentException("Insufficient stock for " + product.getName());
            }

            product.setStock(product.getStock() - quantity);
            order.addItem(new OrderItem(productId, product.getName(), quantity, product.getPrice()));
        }

        data.getOrders().put(order.getId(), order);
        save();
        return order;
    }

    public List<Order> listOrders() {
        return data.getOrders().values().stream()
                .sorted(Comparator.comparingInt(Order::getId))
                .toList();
    }

    public SalesReport generateSalesReport() {
        List<Order> orders = new ArrayList<>(data.getOrders().values());
        double totalRevenue = orders.stream().mapToDouble(Order::getTotal).sum();
        int totalOrders = orders.size();
        int totalItems = orders.stream()
                .flatMap(order -> order.getItems().stream())
                .mapToInt(OrderItem::getQuantity)
                .sum();

        return new SalesReport(totalOrders, totalItems, totalRevenue);
    }

    public void resetToDefaultData() {
        data.reset();
        bootstrapDefaults();
        save();
    }

    private Product requireProduct(int id) {
        Product product = data.getProducts().get(id);
        if (product == null) {
            throw new IllegalArgumentException("Product not found: " + id);
        }
        return product;
    }

    private Customer requireCustomer(int id) {
        Customer customer = data.getCustomers().get(id);
        if (customer == null) {
            throw new IllegalArgumentException("Customer not found: " + id);
        }
        return customer;
    }

    private void validatePrice(double price) {
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0");
        }
    }

    private void validateStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative");
        }
    }

    private void validateText(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(field + " cannot be empty");
        }
    }

    private void save() {
        database.save(data);
    }

    public record SalesReport(int totalOrders, int totalItemsSold, double totalRevenue) {
        public double averageOrderValue() {
            if (totalOrders == 0) {
                return 0;
            }
            return totalRevenue / totalOrders;
        }
    }
}
