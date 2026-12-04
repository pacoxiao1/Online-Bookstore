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

import com.project.bookstore.entity.Author;
import com.project.bookstore.entity.Book;
import com.project.bookstore.service.AuthorService;
import com.project.bookstore.service.BookAuthorsService;

@RestController
@RequestMapping("/api/authors")
public class AuthorController {

    private final AuthorService authorService;
    private final BookAuthorsService bookAuthorsService;

    public AuthorController(AuthorService authorService, BookAuthorsService bookAuthorsService) {
        this.authorService = authorService;
        this.bookAuthorsService = bookAuthorsService;
    }

    public record AuthorRequest(String firstName, String lastName, String penName) {}

    @PostMapping
    public Author createAuthor(@RequestBody AuthorRequest body) throws SQLException {
        return authorService.createAuthor(body.firstName(), body.lastName(), body.penName());
    }

    @GetMapping
    public List<Author> getAllAuthors() throws SQLException {
        return authorService.getAllAuthors();
    }

    @GetMapping("/{authorID}")
    public Author getAuthor(@PathVariable int authorID) throws SQLException {
        return authorService.getAuthor(authorID);
    }

    @GetMapping("/{authorID}/books")
    public List<Book> getBooks(@PathVariable int authorID) throws SQLException {
        return bookAuthorsService.getBooksForAuthor(authorID);
    }

    @PutMapping("/{authorID}")
    public Author updateAuthor(@PathVariable int authorID, @RequestBody AuthorRequest body) throws SQLException {
        Author author = new Author(authorID, body.firstName(), body.lastName(), body.penName());
        authorService.updateAuthor(author);
        return authorService.getAuthor(authorID);
    }

    @DeleteMapping("/{authorID}")
    public void deleteAuthor(@PathVariable int authorID) throws SQLException {
        authorService.deleteAuthor(authorID);
    }
}
