package com.project.bookstore.service;

import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.bookstore.dao.PublisherDAO;
import com.project.bookstore.dao.PublisherDAOImpl;
import com.project.bookstore.entity.Publisher;

@Service
public class PublisherService {

    private final PublisherDAO publisherDAO;

    @Autowired
    public PublisherService() {
        this(new PublisherDAOImpl());
    }

    public PublisherService(PublisherDAO publisherDAO) {
        this.publisherDAO = publisherDAO;
    }

    public Publisher createPublisher(String publisherName, String publisherLanguage) throws SQLException {
        validatePublisher(publisherName, publisherLanguage);
        Publisher publisher = new Publisher(0, publisherName.trim(), publisherLanguage.trim());
        publisherDAO.addPublisher(publisher); // sets the generated PublisherID on the object
        return publisher;
    }

    public Publisher getPublisher(int publisherID) throws SQLException {
        Publisher publisher = publisherDAO.getPublisher(publisherID);
        if (publisher == null) {
            throw new IllegalArgumentException("No publisher found with ID " + publisherID);
        }
        return publisher;
    }

    public List<Publisher> getAllPublishers() throws SQLException {
        return publisherDAO.getAllPublishers();
    }

    public void updatePublisher(Publisher publisher) throws SQLException {
        if (publisher == null) {
            throw new IllegalArgumentException("Publisher cannot be null");
        }
        validatePublisher(publisher.getPublisherName(), publisher.getPublisherLanguage());
        getPublisher(publisher.getPublisherID()); // makes sure the publisher exists first
        publisher.setPublisherName(publisher.getPublisherName().trim());
        publisher.setPublisherLanguage(publisher.getPublisherLanguage().trim());
        publisherDAO.updatePublisher(publisher);
    }

    public void deletePublisher(int publisherID) throws SQLException {
        getPublisher(publisherID); // makes sure the publisher exists first
        try {
            publisherDAO.deletePublisher(publisherID);
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("FOREIGN KEY")) {
                throw new IllegalArgumentException("This publisher has books and can't be deleted");
            }
            throw e;
        }
    }

    private void validatePublisher(String publisherName, String publisherLanguage) {
        if (publisherName == null || publisherName.isBlank()) {
            throw new IllegalArgumentException("Publisher name is required");
        }
        if (publisherLanguage == null || publisherLanguage.isBlank()) {
            throw new IllegalArgumentException("Publisher language is required");
        }
    }
}
