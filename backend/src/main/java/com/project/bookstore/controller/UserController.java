package com.project.bookstore.controller;

import java.sql.SQLException;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.bookstore.entity.User;
import com.project.bookstore.service.UserService;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    public record LoginRequest(String email, String password) {}

    @PostMapping("/register")
    public User register(@RequestBody User user) throws SQLException {
        return userService.createCustomer(user);
    }

    @PostMapping("/staff")
    public User createStaff(@RequestBody User user) throws SQLException {
        return userService.createStaff(user);
    }

    @PostMapping("/login")
    public User login(@RequestBody LoginRequest body) throws SQLException {
        return userService.login(body.email(), body.password());
    }

    @GetMapping
    public List<User> getAllUsers() throws SQLException {
        return userService.getAllUsers();
    }

    @GetMapping("/{userID}")
    public User getUser(@PathVariable int userID) throws SQLException {
        return userService.getUser(userID);
    }

    @PutMapping("/{userID}")
    public User updateUser(@PathVariable int userID, @RequestBody User changes) throws SQLException {
        changes.setUserID(userID);
        return userService.updateUser(changes);
    }

    @DeleteMapping("/{userID}")
    public void deleteUser(@PathVariable int userID) throws SQLException {
        userService.deleteUser(userID);
    }
}
