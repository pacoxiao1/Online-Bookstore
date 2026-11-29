package com.project.bookstore.dao;

import java.sql.SQLException;
import java.util.List;

import com.project.bookstore.entity.Order;
import com.project.bookstore.entity.OrderItems;

public interface OrderDAO {
    // Create: creates order and its items and lowers stock for items bought.
    int placeOrder(Order order, List<OrderItems> items) throws SQLException;

    // Read: returns null/ empty list when no row matches
    Order getOrderByID(int orderID) throws SQLException;
    List<Order> getOrdersByUser(int userID) throws SQLException;
    List<Order> getAllOrders() throws SQLException;
    List<OrderItems> getOrderItems(int orderID) throws SQLException;

    // Update / Delete: returns true if a row was changed
    boolean updateOrder(Order order) throws SQLException;
    boolean updateOrderStatus(int orderID, String orderStatus) throws SQLException;

    // Sets a Pending order to Canceled and puts its books back in stock; false if it wasn't Pending
    boolean cancelOrder(int orderID) throws SQLException;
    boolean deleteOrder(int orderID) throws SQLException;
}
