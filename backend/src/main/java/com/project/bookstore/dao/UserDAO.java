package com.project.bookstore.dao;

import java.sql.SQLException;
import java.util.List;

import com.project.bookstore.entity.User;

public interface UserDAO {
    // Create: inserts the user, sets its generated ID, and returns that ID
    int addUser(User user) throws SQLException;

    // Read: return null when no row matches
    User getUserByID(int userID) throws SQLException;
    User getUserByEmail(String email) throws SQLException;
    List<User> getAllUsers() throws SQLException;

    // Update / Delete: return true if a row was changed
    boolean updateUser(User user) throws SQLException;
    boolean deleteUser(int userID) throws SQLException;
}
