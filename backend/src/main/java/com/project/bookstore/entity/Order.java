package com.project.bookstore.entity;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonCreator;

public class Order {
    // Allowed OrderStatus values; create_schema.sql enforces the same list with a CHECK constraint
    public static final String PENDING = "Pending";
    public static final String SHIPPED = "Shipped";
    public static final String CANCELED = "Canceled";

    private int orderID;
    private int userID;
    private LocalDateTime orderDate;
    private double totalCost;
    private String shippingAddress;
    private String orderStatus;

    public Order() {}

    // Jackson must build request JSON with the no-arg constructor + setters, not this one
    @JsonCreator(mode = JsonCreator.Mode.DISABLED)
    public Order(int orderID, int userID, LocalDateTime orderDate, double totalCost, String shippingAddress, String orderStatus) {
        this.orderID = orderID;
        this.userID = userID;
        this.orderDate = orderDate;
        this.totalCost = totalCost;
        this.shippingAddress = shippingAddress;
        this.orderStatus = orderStatus;
    }

    // Getters
    public int getOrderID() { return orderID; }
    public int getUserID() { return userID; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public double getTotalCost() { return totalCost; }
    public String getShippingAddress() { return shippingAddress; }
    public String getOrderStatus() { return orderStatus; }

    // Setters
    public void setOrderID(int orderID) { this.orderID = orderID; }
    public void setUserID(int userID) { this.userID = userID; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
    public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }

    public static boolean isValidStatus(String status) {
        return PENDING.equals(status) || SHIPPED.equals(status) || CANCELED.equals(status);
    }
}
