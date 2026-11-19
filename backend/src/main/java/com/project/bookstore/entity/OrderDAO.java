package com.project.bookstore.entity;

public interface OrderDAO {
    void addOrder(Order order);
    Order getOrderbyID(Order order);
    void deleteOrder(Order order);
    void updateBook(Order order);
}
