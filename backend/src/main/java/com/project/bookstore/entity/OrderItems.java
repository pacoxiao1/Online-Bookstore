package com.project.bookstore.entity;

import com.fasterxml.jackson.annotation.JsonCreator;

public class OrderItems {
    private int orderID;
    private int bookID;
    private int quantity;

    public OrderItems() {}

    // Jackson must build request JSON with the no-arg constructor + setters, not this one
    @JsonCreator(mode = JsonCreator.Mode.DISABLED)
    public OrderItems(int orderID, int bookID, int quantity) {
        this.orderID = orderID;
        this.bookID = bookID;
        this.quantity = quantity;
    }

    // getters
    public int getOrderID() { return orderID; }
    public int getBookID() { return bookID; }
    public int getQuantity() { return quantity; }

    // setters
    public void setOrderID(int orderID) { this.orderID = orderID; }
    public void setBookID(int bookID) { this.bookID = bookID; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
}
