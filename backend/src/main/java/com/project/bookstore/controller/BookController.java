package com.project.bookstore.controller;

import java.sql.SQLException;
import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.bookstore.entity.Author;
import com.project.bookstore.entity.Book;
import com.project.bookstore.service.BookAuthorsService;
import com.project.bookstore.service.BookService;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;
    private final BookAuthorsService bookAuthorsService;

    public BookController(BookService bookService, BookAuthorsService bookAuthorsService) {
        this.bookService = bookService;
        this.bookAuthorsService = bookAuthorsService;
    }

    public record BookRequest(String title, float price, String genre, int quantity, String isbn, String bookStatus, int publisherID) {}

    public record QuantityRequest(int change) {}

    public record AuthorLinkRequest(int authorID) {}

    @PostMapping
    public Book createBook(@RequestBody BookRequest body) throws SQLException {
        return bookService.createBook(
            body.title(), body.price(), body.genre(), body.quantity(), body.isbn(), body.bookStatus(), body.publisherID());
    }

    @GetMapping
    public List<Book> getAllBooks() throws SQLException {
        return bookService.getAllBooks();
    }

    @GetMapping("/{bookID}")
    public Book getBook(@PathVariable int bookID) throws SQLException {
        return bookService.getBook(bookID);
    }

    @PutMapping("/{bookID}")
    public Book updateBook(@PathVariable int bookID, @RequestBody BookRequest body) throws SQLException {
        Book book = new Book(
            bookID, body.title(), body.price(), body.genre(), body.quantity(), body.isbn(), body.bookStatus(), body.publisherID());
        bookService.updateBook(book);
        return bookService.getBook(bookID);
    }

    @PatchMapping("/{bookID}/quantity")
    public Book adjustQuantity(@PathVariable int bookID, @RequestBody QuantityRequest body) throws SQLException {
        bookService.adjustQuantity(bookID, body.change());
        return bookService.getBook(bookID);
    }

    @DeleteMapping("/{bookID}")
    public void deleteBook(@PathVariable int bookID) throws SQLException {
        bookService.deleteBook(bookID);
    }

    @GetMapping("/{bookID}/authors")
    public List<Author> getAuthors(@PathVariable int bookID) throws SQLException {
        return bookAuthorsService.getAuthorsForBook(bookID);
    }

    @PostMapping("/{bookID}/authors")
    public List<Author> addAuthor(@PathVariable int bookID, @RequestBody AuthorLinkRequest body) throws SQLException {
        bookAuthorsService.addAuthor(bookID, body.authorID());
        return bookAuthorsService.getAuthorsForBook(bookID);
    }

    @DeleteMapping("/{bookID}/authors/{authorID}")
    public void removeAuthor(@PathVariable int bookID, @PathVariable int authorID) throws SQLException {
        bookAuthorsService.removeAuthor(bookID, authorID);
    }
}
