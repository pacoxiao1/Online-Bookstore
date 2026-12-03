package com.project.bookstore.dao;

import java.sql.SQLException;
import java.util.List;

import com.project.bookstore.entity.Publisher;

public interface PublisherDAO {
    // Create: inserts the publisher, sets its generated ID, and returns that ID
    int addPublisher(Publisher publisher) throws SQLException;

    // Read: return null when no row matches
    Publisher getPublisher(int PublisherID) throws SQLException;
    List<Publisher> getAllPublishers() throws SQLException;

    // Update / Delete: return true if a row was changed
    boolean updatePublisher(Publisher publisher) throws SQLException;
    boolean deletePublisher(int PublisherID) throws SQLException;
}
