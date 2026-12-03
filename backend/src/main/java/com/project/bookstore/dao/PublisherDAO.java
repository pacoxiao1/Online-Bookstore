package com.project.bookstore.dao;

import java.sql.SQLException;
import com.project.bookstore.entity.Publisher;

public interface PublisherDAO {
    void addPublisher(Publisher publisher) throws SQLException;
    Publisher getPublisherByID(int PublisherID) throws SQLException;
    void deletePublisher(int publisherID) throws SQLException;
    void updatePublisher(Publisher publisher) throws SQLException;
}
