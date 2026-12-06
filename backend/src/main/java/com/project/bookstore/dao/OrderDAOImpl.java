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


    // SQL for the Orders and OrderItems tables, plus the Books price/stock lookups an order needs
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

    // Places an order in one transaction: takes the stock, inserts the order, then inserts its items.
    // Either all of it is saved or none of it is.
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
                // Price comes from the Books table, not the client, so the total can't be faked.
                // Stock is taken now; if any book is short, the exception below rolls back
                // the stock already taken for earlier items.
                double total = 0;
                for (OrderItems item : items) {
                    if (item.getQuantity() <= 0) {
                        throw new IllegalArgumentException("Quantity must be positive for book " + item.getBookID());
                    }
                    total += getBookPrice(conn, item.getBookID()) * item.getQuantity();
                    decrementStock(conn, item.getBookID(), item.getQuantity());
                }
                order.setTotalCost(total);

                // The order row must exist first so its generated OrderID can be used by the items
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
                // rollback on error so no stock is lost and no half-built order is left behind
                conn.rollback();
                throw e;
            }
        }
    }

    // Returns the order with the given ID, or null if none exists
    @Override
    public Order getOrderByID(int orderID) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, orderID);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapOrder(rs) : null;
            }
        }
    }

    // Returns a user's orders, newest first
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

    // Returns every order, newest first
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

    // Returns the line items (book and quantity) of an order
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

    // Overwrites the order's columns; returns false if the ID doesn't exist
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

    // Changes only the order's status; returns false if the ID doesn't exist
    @Override
    public boolean updateOrderStatus(int orderID, String orderStatus) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE_STATUS)) {
            ps.setString(1, orderStatus);
            ps.setInt(2, orderID);
            return ps.executeUpdate() > 0;
        }
    }

    // Cancels a Pending order and puts its books back in stock, in one transaction.
    // Returns false if the order doesn't exist or isn't Pending.
    @Override
    public boolean cancelOrder(int orderID) throws SQLException {
        // Read the items first so we know how much stock to return
        List<OrderItems> items = getOrderItems(orderID);
        try (Connection conn = Database.getConnection()) {
            // The status change and the restock must succeed or fail together
            conn.setAutoCommit(false);
            try (PreparedStatement cancel = conn.prepareStatement(CANCEL_ORDER);
                 PreparedStatement restock = conn.prepareStatement(INCREMENT_STOCK)) {
                // Change the status first; 0 rows means it wasn't Pending (or doesn't exist),
                // so stop before restocking anything
                cancel.setInt(1, orderID);
                if (cancel.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
                // Give each book's quantity back to the Books table
                for (OrderItems item : items) {
                    restock.setInt(1, item.getQuantity());
                    restock.setInt(2, item.getBookID());
                    restock.addBatch();
                }
                restock.executeBatch();
                conn.commit();
                return true;
            } catch (SQLException e) {
                // undo the status change if restocking failed
                conn.rollback();
                throw e;
            }
        }
    }

    // Deletes an order and its items in one transaction. Stock is not returned.
    @Override
    public boolean deleteOrder(int orderID) throws SQLException {
        try (Connection conn = Database.getConnection()) {
            // Both deletes must succeed together so no orphaned items or itemless order is left
            conn.setAutoCommit(false);
            try (PreparedStatement deleteItems = conn.prepareStatement(DELETE_ITEMS);
                 PreparedStatement deleteOrder = conn.prepareStatement(DELETE_ORDER)) {
                // Delete the items first, because OrderItems has a foreign key to Orders
                deleteItems.setInt(1, orderID);
                deleteItems.executeUpdate();
                // Now the order row can be removed
                deleteOrder.setInt(1, orderID);
                boolean deleted = deleteOrder.executeUpdate() > 0;
                conn.commit();
                return deleted;
            } catch (SQLException e) {
                // put the items back if the order delete failed
                conn.rollback();
                throw e;
            }
        }
    }

    // Inserts the order row on the caller's connection and returns its generated OrderID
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

    // Looks up a book's current price; fails if the book doesn't exist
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

    // Removes stock for a book; fails if there isn't enough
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
