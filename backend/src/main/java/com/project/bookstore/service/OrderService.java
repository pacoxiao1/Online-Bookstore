package com.project.bookstore.service;

import static com.project.bookstore.service.UserService.requireText;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.project.bookstore.dao.OrderDAO;
import com.project.bookstore.dao.OrderDAOImpl;
import com.project.bookstore.entity.Order;
import com.project.bookstore.entity.OrderItems;

// Order rules: only Pending orders can change. Pending -> Shipped or Pending -> Canceled;
// canceling puts the books back in stock. Rule violations throw IllegalArgumentException.
@Service
public class OrderService {

    private final OrderDAO orderDAO = new OrderDAOImpl();

    // The DAO throws IllegalArgumentException for a missing book and IllegalStateException for low stock
    public Order placeOrder(int userID, String shippingAddress, List<OrderItems> items) throws SQLException {
        requireText(shippingAddress, "Shipping address");
        Order order = new Order(0, userID, LocalDateTime.now(), 0, shippingAddress, Order.PENDING);
        orderDAO.placeOrder(order, mergeDuplicateBooks(items));
        return order;
    }

    public Order getOrder(int orderID) throws SQLException {
        Order order = orderDAO.getOrderByID(orderID);
        if (order == null) {
            throw new IllegalArgumentException("Order " + orderID + " not found");
        }
        return order;
    }

    public List<OrderItems> getOrderItems(int orderID) throws SQLException {
        return orderDAO.getOrderItems(orderID);
    }

    public List<Order> getOrdersByUser(int userID) throws SQLException {
        return orderDAO.getOrdersByUser(userID);
    }

    public List<Order> getAllOrders() throws SQLException {
        return orderDAO.getAllOrders();
    }

    public Order updateShippingAddress(int orderID, String shippingAddress) throws SQLException {
        requireText(shippingAddress, "Shipping address");
        Order order = getOrder(orderID);
        requirePending(order);
        order.setShippingAddress(shippingAddress);
        orderDAO.updateOrder(order);
        return order;
    }

    public Order updateOrderStatus(int orderID, String newStatus) throws SQLException {
        if (!Order.isValidStatus(newStatus)) {
            throw new IllegalArgumentException(
                    "Status must be " + Order.PENDING + ", " + Order.SHIPPED + ", or " + Order.CANCELED);
        }
        if (Order.CANCELED.equals(newStatus)) {
            return cancelOrder(orderID);
        }
        Order order = getOrder(orderID);
        requirePending(order);
        orderDAO.updateOrderStatus(orderID, newStatus);
        order.setOrderStatus(newStatus);
        return order;
    }

    public Order cancelOrder(int orderID) throws SQLException {
        Order order = getOrder(orderID);
        requirePending(order);
        orderDAO.cancelOrder(orderID);
        order.setOrderStatus(Order.CANCELED);
        return order;
    }

    // Doesn't restock; cancel first if the books should go back on the shelf
    public void deleteOrder(int orderID) throws SQLException {
        if (!orderDAO.deleteOrder(orderID)) {
            throw new IllegalArgumentException("Order " + orderID + " not found");
        }
    }

    private void requirePending(Order order) {
        if (!Order.PENDING.equals(order.getOrderStatus())) {
            throw new IllegalArgumentException("Only Pending orders can be changed");
        }
    }

    // Combines repeated books into one line, since OrderItems allows each book once per order
    private List<OrderItems> mergeDuplicateBooks(List<OrderItems> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("An order must contain at least one item");
        }
        Map<Integer, Integer> quantities = new LinkedHashMap<>();
        for (OrderItems item : items) {
            if (item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Quantity must be positive for book " + item.getBookID());
            }
            quantities.merge(item.getBookID(), item.getQuantity(), Integer::sum);
        }
        List<OrderItems> merged = new ArrayList<>();
        quantities.forEach((bookID, quantity) -> merged.add(new OrderItems(0, bookID, quantity)));
        return merged;
    }
}
