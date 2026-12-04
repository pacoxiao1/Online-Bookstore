package com.project.bookstore.service;

import java.sql.SQLException;
import java.util.List;

import org.springframework.stereotype.Service;

import com.project.bookstore.dao.BookAuthorsDAO;
import com.project.bookstore.dao.BookAuthorsDAOImpl;
import com.project.bookstore.entity.Author;
import com.project.bookstore.entity.Book;

@Service
public class BookAuthorsService {

    private final BookAuthorsDAO bookAuthorsDAO = new BookAuthorsDAOImpl();
    private final BookService bookService;
    private final AuthorService authorService;

    public BookAuthorsService(BookService bookService, AuthorService authorService) {
        this.bookService = bookService;
        this.authorService = authorService;
    }

    public void addAuthor(int bookID, int authorID) throws SQLException {
        bookService.getBook(bookID);
        authorService.getAuthor(authorID);
        if (bookAuthorsDAO.linkExists(bookID, authorID)) {
            throw new IllegalArgumentException("This author is already linked to the book");
        }
        bookAuthorsDAO.addBookAuthor(bookID, authorID);
    }

    public void removeAuthor(int bookID, int authorID) throws SQLException {
        if (!bookAuthorsDAO.removeBookAuthor(bookID, authorID)) {
            throw new IllegalArgumentException("This author is not linked to the book");
        }
    }

    public List<Author> getAuthorsForBook(int bookID) throws SQLException {
        bookService.getBook(bookID);
        return bookAuthorsDAO.getAuthorsByBook(bookID);
    }

    public List<Book> getBooksForAuthor(int authorID) throws SQLException {
        authorService.getAuthor(authorID);
        return bookAuthorsDAO.getBooksByAuthor(authorID);
    }
}
