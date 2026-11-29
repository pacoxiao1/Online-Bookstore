package com.project.bookstore.entity;

public class OrderItems {
    int OrderID;
    int BookID;
    int Quantity;

    public OrderItems() {}

    public OrderItems(int OrderID, int BookID, int Quantity) {
        this.OrderID = OrderID;
        this.BookID = BookID;
        this.Quantity = Quantity;
    }

    public int getOrderID() { return OrderID; }
    public int getBookID() { return BookID; }
    public int getQuantity() { return Quantity; }

    public void setOrderID(int OrderID) { this.OrderID = OrderID; }
    public void setBookID(int BookID) { this.BookID = BookID; }
    public void setQuantity(int Quantity) { this.Quantity = Quantity; }
}