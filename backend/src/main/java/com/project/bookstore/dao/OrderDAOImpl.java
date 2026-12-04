package com.project.bookstore.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.project.bookstore.Database;
import com.project.bookstore.entity.Order;
import com.project.bookstore.entity.OrderItems;

public class OrderDAOImpl implements OrderDAO {


    // SQL QUERY CONSTANTS
    private static final String INSERT_ORDER = "INSERT INTO Orders (UserID, OrderDate, TotalCost, ShippingAddress, OrderStatus) VALUES (?, ?, ?, ?, ?)";
    private static final String INSERT_ITEM = "INSERT INTO OrderItems (OrderID, BookID, Quantity) VALUES (?, ?, ?)";
    private static final String SELECT_BY_ID = "SELECT * FROM Orders WHERE OrderID = ?";
    private static final String SELECT_BY_USER = "SELECT * FROM Orders WHERE UserID = ? ORDER BY OrderDate DESC";
    private static final String SELECT_ALL = "SELECT * FROM Orders ORDER BY OrderDate DESC";
    private static final String SELECT_ITEMS = "SELECT * FROM OrderItems WHERE OrderID = ?";
    private static final String UPDATE = "UPDATE Orders SET UserID = ?, OrderDate = ?, TotalCost = ?, ShippingAddress = ?, OrderStatus = ? WHERE OrderID = ?";
    private static final String UPDATE_STATUS = "UPDATE Orders SET OrderStatus = ? WHERE OrderID = ?";
    private static final String DELETE_ITEMS = "DELETE FROM OrderItems WHERE OrderID = ?";
    private static final String DELETE_ORDER = "DELETE FROM Orders WHERE OrderID = ?";
    private static final String SELECT_BOOK_PRICE = "SELECT Price FROM Books WHERE BookID = ?";
    
    // No negative decrement possible
    private static final String DECREMENT_STOCK = "UPDATE Books SET Quantity = Quantity - ? WHERE BookID = ? AND Quantity >= ?";
    private static final String INCREMENT_STOCK = "UPDATE Books SET Quantity = Quantity + ? WHERE BookID = ?";
    // Only a Pending order can be canceled, so canceling twice can't restock twice
    private static final String CANCEL_ORDER = "UPDATE Orders SET OrderStatus = '" + Order.CANCELED
            + "' WHERE OrderID = ? AND OrderStatus = '" + Order.PENDING + "'";

    @Override
    public int placeOrder(Order order, List<OrderItems> items) throws SQLException {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("An order must contain at least one item");
        }
        if (order.getOrderDate() == null) {
            order.setOrderDate(LocalDateTime.now());
        }
        if (order.getOrderStatus() == null) {
            order.setOrderStatus(Order.PENDING);
        }

        try (Connection conn = Database.getConnection()) {
            // don't auto commit because we want a transaction
            conn.setAutoCommit(false);
            try {
                double total = 0;
                for (OrderItems item : items) {
                    if (item.getQuantity() <= 0) {
                        throw new IllegalArgumentException("Quantity must be positive for book " + item.getBookID());
                    }
                    total += getBookPrice(conn, item.getBookID()) * item.getQuantity();
                    decrementStock(conn, item.getBookID(), item.getQuantity());
                }
                order.setTotalCost(total);

                int orderID = insertOrder(conn, order);
                try (PreparedStatement ps = conn.prepareStatement(INSERT_ITEM)) {
                    for (OrderItems item : items) {
                        item.setOrderID(orderID);
                        ps.setInt(1, orderID);
                        ps.setInt(2, item.getBookID());
                        ps.setInt(3, item.getQuantity());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }

                // commit the completed transaction
                conn.commit();
                return orderID;
            } catch (SQLException | RuntimeException e) {
                // rollback on error
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public Order getOrderByID(int orderID) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, orderID);
            try (ResultSet rs = ps.executeQuery()) {
                // returns null if item doesn't exist
                return rs.next() ? mapOrder(rs) : null;
            }
        }
    }

    @Override
    public List<Order> getOrdersByUser(int userID) throws SQLException {
        List<Order> orders = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_USER)) {
            ps.setInt(1, userID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapOrder(rs));
                }
            }
        }
        return orders;
    }

    @Override
    public List<Order> getAllOrders() throws SQLException {
        List<Order> orders = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                orders.add(mapOrder(rs));
            }
        }
        return orders;
    }

    @Override
    public List<OrderItems> getOrderItems(int orderID) throws SQLException {
        List<OrderItems> items = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ITEMS)) {
            ps.setInt(1, orderID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(new OrderItems(rs.getInt("OrderID"), rs.getInt("BookID"), rs.getInt("Quantity")));
                }
            }
        }
        return items;
    }

    @Override
    public boolean updateOrder(Order order) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setInt(1, order.getUserID());
            ps.setString(2, order.getOrderDate() == null ? null : order.getOrderDate().toString());
            ps.setDouble(3, order.getTotalCost());
            ps.setString(4, order.getShippingAddress());
            ps.setString(5, order.getOrderStatus());
            ps.setInt(6, order.getOrderID());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updateOrderStatus(int orderID, String orderStatus) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_STATUS)) {
            ps.setString(1, orderStatus);
            ps.setInt(2, orderID);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean cancelOrder(int orderID) throws SQLException {
        List<OrderItems> items = getOrderItems(orderID);
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement cancel = conn.prepareStatement(CANCEL_ORDER);
                 PreparedStatement restock = conn.prepareStatement(INCREMENT_STOCK)) {
                cancel.setInt(1, orderID);
                if (cancel.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
                for (OrderItems item : items) {
                    restock.setInt(1, item.getQuantity());
                    restock.setInt(2, item.getBookID());
                    restock.addBatch();
                }
                restock.executeBatch();
                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // Deletes the order's items first so the OrderItems foreign key isn't violated.
    @Override
    public boolean deleteOrder(int orderID) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement deleteItems = conn.prepareStatement(DELETE_ITEMS);
                 PreparedStatement deleteOrder = conn.prepareStatement(DELETE_ORDER)) {
                deleteItems.setInt(1, orderID);
                deleteItems.executeUpdate();
                deleteOrder.setInt(1, orderID);
                boolean deleted = deleteOrder.executeUpdate() > 0;
                conn.commit();
                return deleted;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private int insertOrder(Connection conn, Order order) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(INSERT_ORDER, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getUserID());
            ps.setString(2, order.getOrderDate() == null ? null : order.getOrderDate().toString());
            ps.setDouble(3, order.getTotalCost());
            ps.setString(4, order.getShippingAddress());
            ps.setString(5, order.getOrderStatus());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    order.setOrderID(keys.getInt(1));
                }
            }
            return order.getOrderID();
        }
    }

    private double getBookPrice(Connection conn, int bookID) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(SELECT_BOOK_PRICE)) {
            ps.setInt(1, bookID);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Book " + bookID + " does not exist");
                }
                return rs.getDouble("Price");
            }
        }
    }

    private void decrementStock(Connection conn, int bookID, int quantity) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(DECREMENT_STOCK)) {
            ps.setInt(1, quantity);
            ps.setInt(2, bookID);
            ps.setInt(3, quantity);
            if (ps.executeUpdate() == 0) {
                throw new IllegalStateException("Not enough stock for book " + bookID);
            }
        }
    }

    // map result set to Order entity 
    private Order mapOrder(ResultSet rs) throws SQLException {
        String date = rs.getString("OrderDate");
        return new Order(
                rs.getInt("OrderID"),
                rs.getInt("UserID"),
                date == null ? null : LocalDateTime.parse(date.replace(' ', 'T')),
                rs.getDouble("TotalCost"),
                rs.getString("ShippingAddress"),
                rs.getString("OrderStatus"));
    }
}
