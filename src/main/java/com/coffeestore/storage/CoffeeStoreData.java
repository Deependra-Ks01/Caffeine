package com.coffeestore.storage;

import com.coffeestore.model.Customer;
import com.coffeestore.model.Order;
import com.coffeestore.model.Product;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

public class CoffeeStoreData implements Serializable {
    private static final long serialVersionUID = 1011034792554477084L;

    private final Map<Integer, Product> products = new LinkedHashMap<>();
    private final Map<Integer, Customer> customers = new LinkedHashMap<>();
    private final Map<Integer, Order> orders = new LinkedHashMap<>();

    private int nextProductId = 1;
    private int nextCustomerId = 1;
    private int nextOrderId = 1;

    public Map<Integer, Product> getProducts() {
        return products;
    }

    public Map<Integer, Customer> getCustomers() {
        return customers;
    }

    public Map<Integer, Order> getOrders() {
        return orders;
    }

    public int getNextProductId() {
        return nextProductId++;
    }

    public int getNextCustomerId() {
        return nextCustomerId++;
    }

    public int getNextOrderId() {
        return nextOrderId++;
    }

    public void setNextProductId(int nextProductId) {
        this.nextProductId = nextProductId;
    }

    public void setNextCustomerId(int nextCustomerId) {
        this.nextCustomerId = nextCustomerId;
    }

    public void setNextOrderId(int nextOrderId) {
        this.nextOrderId = nextOrderId;
    }

    public void reset() {
        products.clear();
        customers.clear();
        orders.clear();
        nextProductId = 1;
        nextCustomerId = 1;
        nextOrderId = 1;
    }
}
