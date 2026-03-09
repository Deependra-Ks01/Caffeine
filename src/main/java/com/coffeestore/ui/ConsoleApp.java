package com.coffeestore.ui;

import com.coffeestore.model.Customer;
import com.coffeestore.model.Order;
import com.coffeestore.model.PaymentMethod;
import com.coffeestore.model.Product;
import com.coffeestore.service.CoffeeStoreService;
import com.coffeestore.service.CoffeeStoreService.SalesReport;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleApp {
    private final CoffeeStoreService service;
    private final Scanner scanner;

    public ConsoleApp(CoffeeStoreService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readInt("Choose option: ");
            try {
                switch (choice) {
                    case 1 -> manageProducts();
                    case 2 -> manageCustomers();
                    case 3 -> createOrder();
                    case 4 -> viewOrders();
                    case 5 -> viewSalesReport();
                    case 0 -> running = false;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye.");
    }

    private void printMainMenu() {
        System.out.println("\n=== Coffee Store Management ===");
        System.out.println("1. Manage Products");
        System.out.println("2. Manage Customers");
        System.out.println("3. Create Order");
        System.out.println("4. View Orders");
        System.out.println("5. Sales Report");
        System.out.println("0. Exit");
    }

    private void manageProducts() {
        System.out.println("\n--- Product Menu ---");
        System.out.println("1. List Products");
        System.out.println("2. Add Product");
        System.out.println("3. Update Product");
        System.out.println("4. Delete Product");
        int choice = readInt("Choose option: ");

        switch (choice) {
            case 1 -> listProducts();
            case 2 -> addProduct();
            case 3 -> updateProduct();
            case 4 -> deleteProduct();
            default -> System.out.println("Invalid choice.");
        }
    }

    private void manageCustomers() {
        System.out.println("\n--- Customer Menu ---");
        System.out.println("1. List Customers");
        System.out.println("2. Add Customer");
        System.out.println("3. Update Customer");
        System.out.println("4. Delete Customer");
        int choice = readInt("Choose option: ");

        switch (choice) {
            case 1 -> listCustomers();
            case 2 -> addCustomer();
            case 3 -> updateCustomer();
            case 4 -> deleteCustomer();
            default -> System.out.println("Invalid choice.");
        }
    }

    private void listProducts() {
        List<Product> products = service.listProducts();
        if (products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }
        products.forEach(System.out::println);
    }

    private void addProduct() {
        String name = readLine("Name: ");
        String category = readLine("Category: ");
        double price = readDouble("Price: ");
        int stock = readInt("Stock: ");
        Product product = service.addProduct(name, category, price, stock);
        System.out.println("Created: " + product);
    }

    private void updateProduct() {
        int id = readInt("Product ID: ");
        String name = readLine("New name: ");
        String category = readLine("New category: ");
        double price = readDouble("New price: ");
        int stock = readInt("New stock: ");
        Product product = service.updateProduct(id, name, category, price, stock);
        System.out.println("Updated: " + product);
    }

    private void deleteProduct() {
        int id = readInt("Product ID to delete: ");
        service.deleteProduct(id);
        System.out.println("Deleted product " + id);
    }

    private void listCustomers() {
        List<Customer> customers = service.listCustomers();
        if (customers.isEmpty()) {
            System.out.println("No customers found.");
            return;
        }
        customers.forEach(System.out::println);
    }

    private void addCustomer() {
        String name = readLine("Name: ");
        String phone = readLine("Phone: ");
        String email = readLine("Email: ");
        Customer customer = service.addCustomer(name, phone, email);
        System.out.println("Created: " + customer);
    }

    private void updateCustomer() {
        int id = readInt("Customer ID: ");
        String name = readLine("New name: ");
        String phone = readLine("New phone: ");
        String email = readLine("New email: ");
        Customer customer = service.updateCustomer(id, name, phone, email);
        System.out.println("Updated: " + customer);
    }

    private void deleteCustomer() {
        int id = readInt("Customer ID to delete: ");
        service.deleteCustomer(id);
        System.out.println("Deleted customer " + id);
    }

    private void createOrder() {
        listCustomers();
        int customerId = readInt("Customer ID: ");

        Map<Integer, Integer> items = new LinkedHashMap<>();
        while (true) {
            listProducts();
            int productId = readInt("Product ID (0 to finish): ");
            if (productId == 0) {
                break;
            }
            int quantity = readInt("Quantity: ");
            items.put(productId, quantity);
        }

        if (items.isEmpty()) {
            System.out.println("No items selected. Order cancelled.");
            return;
        }

        PaymentMethod paymentMethod = selectPaymentMethod();
        Order order = service.placeOrder(customerId, paymentMethod, items);

        System.out.println("Order created: " + order);
        order.getItems().forEach(item -> System.out.println("  - " + item));
    }

    private PaymentMethod selectPaymentMethod() {
        System.out.println("Payment methods:");
        PaymentMethod[] methods = PaymentMethod.values();
        for (int i = 0; i < methods.length; i++) {
            System.out.printf("%d. %s%n", i + 1, methods[i]);
        }
        int choice = readInt("Select payment method: ");
        if (choice < 1 || choice > methods.length) {
            throw new IllegalArgumentException("Invalid payment method selection");
        }
        return methods[choice - 1];
    }

    private void viewOrders() {
        List<Order> orders = service.listOrders();
        if (orders.isEmpty()) {
            System.out.println("No orders found.");
            return;
        }

        for (Order order : orders) {
            System.out.println(order);
            order.getItems().forEach(item -> System.out.println("  - " + item));
        }
    }

    private void viewSalesReport() {
        SalesReport report = service.generateSalesReport();
        System.out.println("\n--- Sales Report ---");
        System.out.printf("Total Orders: %d%n", report.totalOrders());
        System.out.printf("Total Items Sold: %d%n", report.totalItemsSold());
        System.out.printf("Total Revenue: $%.2f%n", report.totalRevenue());
        System.out.printf("Average Order Value: $%.2f%n", report.averageOrderValue());
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private double readDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                return Double.parseDouble(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }
}
