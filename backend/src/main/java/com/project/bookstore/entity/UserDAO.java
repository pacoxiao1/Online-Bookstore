package com.project.bookstore.entity;

public interface UserDAO {
    void addUser(User user);
    User getUserbyID(int UserID);
    void deleteUser(User user);
    void updateUser(User user);
}
