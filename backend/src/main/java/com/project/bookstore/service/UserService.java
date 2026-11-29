package com.project.bookstore.service;

import java.sql.SQLException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.project.bookstore.dao.UserDAO;
import com.project.bookstore.dao.UserDAOImpl;
import com.project.bookstore.entity.User;

// Rule violations throw IllegalArgumentException; the controller turns it into a 400 response.
@Service
public class UserService {

    private final UserDAO userDAO = new UserDAOImpl();

    // Sign-up: always creates a customer, even if staff=true was sent
    public User createCustomer(User user) throws SQLException {
        return createUser(user, false);
    }

    public User createStaff(User user) throws SQLException {
        return createUser(user, true);
    }

    public User login(String email, String password) throws SQLException {
        User user = userDAO.getUserByEmail(email == null ? null : email.trim().toLowerCase());
        if (user == null || password == null || !password.equals(user.getPassword())) {
            throw new IllegalArgumentException("Incorrect email or password");
        }
        return user;
    }

    public User getUser(int userID) throws SQLException {
        User user = userDAO.getUserByID(userID);
        if (user == null) {
            throw new IllegalArgumentException("User " + userID + " not found");
        }
        return user;
    }

    public List<User> getAllUsers() throws SQLException {
        return userDAO.getAllUsers();
    }

    // Leave password blank to keep the current one
    public User updateUser(User changes) throws SQLException {
        User existing = getUser(changes.getUserID());
        requireText(changes.getFirstName(), "First name");
        requireText(changes.getLastName(), "Last name");
        requireText(changes.getEmail(), "Email");

        existing.setFirstName(changes.getFirstName());
        existing.setLastName(changes.getLastName());
        existing.setEmail(changes.getEmail().trim().toLowerCase());
        existing.setStaff(changes.isStaff());
        if (changes.getPassword() != null && !changes.getPassword().isBlank()) {
            existing.setPassword(changes.getPassword());
        }
        userDAO.updateUser(existing);
        return existing;
    }

    public void deleteUser(int userID) throws SQLException {
        try {
            if (!userDAO.deleteUser(userID)) {
                throw new IllegalArgumentException("User " + userID + " not found");
            }
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("FOREIGN KEY")) {
                throw new IllegalArgumentException("This user has orders or reviews and can't be deleted");
            }
            throw e;
        }
    }

    static void requireText(String value, String label) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(label + " is required");
        }
    }

    private User createUser(User user, boolean isStaff) throws SQLException {
        requireText(user.getFirstName(), "First name");
        requireText(user.getLastName(), "Last name");
        requireText(user.getEmail(), "Email");
        requireText(user.getPassword(), "Password");
        user.setEmail(user.getEmail().trim().toLowerCase());

        if (userDAO.getUserByEmail(user.getEmail()) != null) {
            throw new IllegalArgumentException("Email is already registered");
        }
        user.setStaff(isStaff);
        userDAO.addUser(user);
        return user;
    }
}
