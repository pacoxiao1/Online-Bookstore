package com.project.bookstore.service;

import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.project.bookstore.dao.BookDAO;
import com.project.bookstore.dao.BookDAOImpl;
import com.project.bookstore.entity.Book;

@Service
public class BookService {

    private final BookDAO bookDAO;

    @Autowired
    public BookService() {
        this(new BookDAOImpl());
    }

    public BookService(BookDAO bookDAO) {
        this.bookDAO = bookDAO;
    }

    public Book createBook(String title, float price, String genre, int quantity, String isbn, String bookStatus, int publisherID) throws SQLException {
        validateBook(title, price, genre, quantity, isbn, bookStatus);
        Book book = new Book(0, title.trim(), price, genre.trim(), quantity, isbn.trim(), bookStatus.trim(), publisherID);
        bookDAO.addBook(book); // sets the generated BookID on the object
        return book;
    }

    public Book getBook(int bookID) throws SQLException {
        Book book = bookDAO.getBookByID(bookID);
        if (book == null) {
            throw new IllegalArgumentException("No book found with ID " + bookID);
        }
        return book;
    }

    public List<Book> getAllBooks() throws SQLException {
        return bookDAO.getAllBooks();
    }

    public void updateBook(Book book) throws SQLException {
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null");
        }
        validateBook(book.getTitle(), book.getPrice(), book.getGenre(), book.getQuantity(), book.getISBN(), book.getBookStatus());
        getBook(book.getBookID()); // makes sure the book exists first
        book.setTitle(book.getTitle().trim());
        book.setGenre(book.getGenre().trim());
        book.setISBN(book.getISBN().trim());
        book.setBookStatus(book.getBookStatus().trim());
        bookDAO.updateBook(book);
    }

    public void deleteBook(int bookID) throws SQLException {
        getBook(bookID); // makes sure the book exists first
        try {
            bookDAO.deleteBook(bookID);
        } catch (SQLException e) {
            if (e.getMessage() != null && e.getMessage().contains("FOREIGN KEY")) {
                throw new IllegalArgumentException("This book has orders, reviews, or authors and can't be deleted");
            }
            throw e;
        }
    }

    public void adjustQuantity(int bookID, int change) throws SQLException {
        Book book = getBook(bookID);
        int newQuantity = book.getQuantity() + change;
        if (newQuantity < 0) {
            throw new IllegalArgumentException("Not enough stock. Current quantity: " + book.getQuantity());
        }
        book.setQuantity(newQuantity);
        bookDAO.updateBook(book);
    }

    private void validateBook(String title, float price, String genre, int quantity, String isbn, String bookStatus) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Title is required");
        }
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
        }
        if (genre == null || genre.isBlank()) {
            throw new IllegalArgumentException("Genre is required");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative");
        }
        if (isbn == null || isbn.isBlank()) {
            throw new IllegalArgumentException("ISBN is required");
        }
        if (bookStatus == null || bookStatus.isBlank()) {
            throw new IllegalArgumentException("Book status is required");
        }
    }
}
