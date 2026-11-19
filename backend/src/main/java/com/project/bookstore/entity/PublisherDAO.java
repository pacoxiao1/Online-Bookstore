package com.project.bookstore.entity;

public interface PublisherDAO {
    void addPublisher(Publisher publisher);
    Publisher getPublisher(int PublisherID);
    void deletePublisher(Publisher publisher);
    void updatePublisher(Publisher publisher);
}
