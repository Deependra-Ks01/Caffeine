package com.coffeestore.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Order implements Serializable {
    private int id;
    private int customerId;
    private String customerName;
    private LocalDateTime createdAt;
    private PaymentMethod paymentMethod;
    private List<OrderItem> items = new ArrayList<>();

    public Order() {
    }

    public Order(int id, int customerId, String customerName, LocalDateTime createdAt, PaymentMethod paymentMethod) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.createdAt = createdAt;
        this.paymentMethod = paymentMethod;
    }

    public int getId() {
        return id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void addItem(OrderItem item) {
        items.add(item);
    }

    public double getTotal() {
        return items.stream().mapToDouble(OrderItem::getLineTotal).sum();
    }

    @Override
    public String toString() {
        return String.format("Order #%d | Customer:%s | Items:%d | Total:$%.2f | %s | %s",
                id,
                customerName,
                items.size(),
                getTotal(),
                paymentMethod,
                createdAt);
    }
}
