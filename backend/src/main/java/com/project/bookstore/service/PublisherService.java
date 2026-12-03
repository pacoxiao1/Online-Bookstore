package com.project.bookstore.service;

import java.sql.SQLException;

import com.project.bookstore.dao.PublisherDAO;
import com.project.bookstore.dao.PublisherDAOImpl;
import com.project.bookstore.entity.Publisher;

public class PublisherService {

    private final PublisherDAO publisherDAO;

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
        Publisher publisher = publisherDAO.getPublisherByID(publisherID);
        if (publisher == null) {
            throw new IllegalArgumentException("No publisher found with ID " + publisherID);
        }
        return publisher;
    }

    public void updatePublisher(Publisher publisher) throws SQLException {
        if (publisher == null) {
            throw new IllegalArgumentException("Publisher cannot be null");
        }
        validatePublisher(publisher.getPublisherName(), publisher.getPublisherLanguage());
        getPublisher(publisher.getPublisherID()); // makes sure the publisher exists first
        publisherDAO.updatePublisher(publisher);
    }

    public void deletePublisher(int publisherID) throws SQLException {
        getPublisher(publisherID); // makes sure the publisher exists first
        publisherDAO.deletePublisher(publisherID);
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