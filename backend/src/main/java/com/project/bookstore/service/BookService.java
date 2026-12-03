package com.project.bookstore.service;

import java.sql.SQLException;

import com.project.bookstore.dao.BookDAO;
import com.project.bookstore.dao.BookDAOImpl;
import com.project.bookstore.entity.Book;

public class BookService {

    private final BookDAO bookDAO;

    public BookService() {
        this(new BookDAOImpl());
    }

    public BookService(BookDAO bookDAO) {
        this.bookDAO = bookDAO;
    }

    public Book createBook(float price, int quantity, String isbn, String bookStatus, int publisherID) throws SQLException {
        validateBook(price, quantity, isbn, bookStatus);
        Book book = new Book(0, price, quantity, isbn.trim(), bookStatus.trim(), publisherID);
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

    public void updateBook(Book book) throws SQLException {
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null");
        }
        validateBook(book.getPrice(), book.getQuantity(), book.getISBN(), book.getBookStatus());
        getBook(book.getBookID()); // makes sure the book exists first
        bookDAO.updateBook(book);
    }

    public void deleteBook(int bookID) throws SQLException {
        getBook(bookID); // makes sure the book exists first
        bookDAO.deleteBook(bookID);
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

    private void validateBook(float price, int quantity, String isbn, String bookStatus) {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative");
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