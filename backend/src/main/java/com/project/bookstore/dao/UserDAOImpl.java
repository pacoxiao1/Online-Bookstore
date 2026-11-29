package com.project.bookstore.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.project.bookstore.Database;
import com.project.bookstore.entity.User;

public class UserDAOImpl implements UserDAO {

    // SQL QUERY CONSTANTS
    private static final String INSERT = "INSERT INTO Users (FirstName, LastName, Email, Password, IsStaff) VALUES (?, ?, ?, ?, ?)";
    private static final String SELECT_BY_ID = "SELECT * FROM Users WHERE UserID = ?";
    private static final String SELECT_BY_EMAIL = "SELECT * FROM Users WHERE Email = ?";
    private static final String SELECT_ALL = "SELECT * FROM Users ORDER BY UserID";
    private static final String UPDATE = "UPDATE Users SET FirstName = ?, LastName = ?, Email = ?, Password = ?, IsStaff = ? WHERE UserID = ?";
    private static final String DELETE = "DELETE FROM Users WHERE UserID = ?";

    @Override
    public int addUser(User user) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getFirstName());
            ps.setString(2, user.getLastName());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPassword());
            ps.setBoolean(5, user.isStaff());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    user.setUserID(keys.getInt(1));
                }
            }
            return user.getUserID();
        }
    }

    @Override
    public User getUserByID(int userID) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID)) {
            ps.setInt(1, userID);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public User getUserByEmail(String email) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_BY_EMAIL)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    @Override
    public List<User> getAllUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                users.add(mapRow(rs));
            }
        }
        return users;
    }

    @Override
    public boolean updateUser(User user) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(UPDATE)) {
            ps.setString(1, user.getFirstName());
            ps.setString(2, user.getLastName());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getPassword());
            ps.setBoolean(5, user.isStaff());
            ps.setInt(6, user.getUserID());
            return ps.executeUpdate() > 0;
        }
    }

    // Fails with a foreign key error if the user still has orders or reviews.
    @Override
    public boolean deleteUser(int userID) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(DELETE)) {
            ps.setInt(1, userID);
            return ps.executeUpdate() > 0;
        }
    }
    
    // convert result set to entity
    private User mapRow(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("UserID"),
                rs.getString("FirstName"),
                rs.getString("LastName"),
                rs.getString("Email"),
                rs.getString("Password"),
                rs.getBoolean("IsStaff"));
    }
}
