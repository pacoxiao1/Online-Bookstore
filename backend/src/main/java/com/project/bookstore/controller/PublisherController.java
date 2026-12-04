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

import com.project.bookstore.entity.Publisher;
import com.project.bookstore.service.PublisherService;

@RestController
@RequestMapping("/api/publishers")
public class PublisherController {

    private final PublisherService publisherService;

    public PublisherController(PublisherService publisherService) {
        this.publisherService = publisherService;
    }

    public record PublisherRequest(String publisherName, String publisherLanguage) {}

    @PostMapping
    public Publisher createPublisher(@RequestBody PublisherRequest body) throws SQLException {
        return publisherService.createPublisher(body.publisherName(), body.publisherLanguage());
    }

    @GetMapping
    public List<Publisher> getAllPublishers() throws SQLException {
        return publisherService.getAllPublishers();
    }

    @GetMapping("/{publisherID}")
    public Publisher getPublisher(@PathVariable int publisherID) throws SQLException {
        return publisherService.getPublisher(publisherID);
    }

    @PutMapping("/{publisherID}")
    public Publisher updatePublisher(@PathVariable int publisherID, @RequestBody PublisherRequest body) throws SQLException {
        Publisher publisher = new Publisher(publisherID, body.publisherName(), body.publisherLanguage());
        publisherService.updatePublisher(publisher);
        return publisherService.getPublisher(publisherID);
    }

    @DeleteMapping("/{publisherID}")
    public void deletePublisher(@PathVariable int publisherID) throws SQLException {
        publisherService.deletePublisher(publisherID);
    }
}
