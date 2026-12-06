package com.project.bookstore;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.project.bookstore.entity.Author;
import com.project.bookstore.entity.Book;
import com.project.bookstore.entity.Order;
import com.project.bookstore.entity.OrderItems;
import com.project.bookstore.entity.Publisher;
import com.project.bookstore.entity.Review;
import com.project.bookstore.entity.User;
import com.project.bookstore.service.AuthorService;
import com.project.bookstore.service.BookAuthorsService;
import com.project.bookstore.service.BookService;
import com.project.bookstore.service.OrderService;
import com.project.bookstore.service.PublisherService;
import com.project.bookstore.service.ReviewService;
import com.project.bookstore.service.UserService;

class BookstoreApplicationTests {

    @TempDir
    static Path tempDir;

    @BeforeAll
    static void loadSampleData() throws Exception {
        Path db = tempDir.resolve("bookstore.db");
        System.setProperty("bookstore.db", db.toAbsolutePath().toString().replace('\\', '/'));
        Database.init();
    }

    @Test
    void sampleDataHasAtLeastFifteenRowsInEveryTable() throws Exception {
        assertEquals(22, count("Users"));
        assertEquals(25, count("Publishers"));
        assertEquals(25, count("Authors"));
        assertEquals(25, count("Books"));
        assertEquals(26, count("BookAuthors"));
        assertEquals(15, count("Orders"));
        assertEquals(19, count("OrderItems"));
        assertEquals(15, count("Reviews"));
        assertEquals(0, countWhere("Authors", "PenName is null or trim(PenName) = ''"));
    }

    @Test
    void addUpdateAndDeleteACustomer() throws Exception {
        UserService users = new UserService();
        User created = users.createCustomer(
                new User(0, "Ada", "Tester", "ada.tester@example.com", "secret", true));
        assertFalse(users.getUser(created.getUserID()).isStaff());

        users.updateUser(new User(created.getUserID(), "Ada", "Updated", "ada.tester@example.com", "", false));
        User saved = users.getUser(created.getUserID());
        assertEquals("Updated", saved.getLastName());
        assertEquals("secret", saved.getPassword());

        users.deleteUser(created.getUserID());
        assertThrows(IllegalArgumentException.class, () -> users.getUser(created.getUserID()));
    }

    @Test
    void loginAcceptsTheSampleCustomerAndRejectsABadPassword() throws Exception {
        UserService users = new UserService();
        User customer = users.login("customer@test.com", "password");
        assertEquals(21, customer.getUserID());
        assertFalse(customer.isStaff());
        assertThrows(IllegalArgumentException.class, () -> users.login("customer@test.com", "wrong"));
    }

    @Test
    void cannotDeleteACustomerWhoHasOrders() throws Exception {
        UserService users = new UserService();
        assertThrows(IllegalArgumentException.class, () -> users.deleteUser(21));
        assertEquals("Test", users.getUser(21).getFirstName());
    }

    @Test
    void addUpdateAndDeleteAPublisher() throws Exception {
        PublisherService publishers = new PublisherService();
        Publisher created = publishers.createPublisher("Test Press", "English");
        created.setPublisherLanguage("Spanish");
        publishers.updatePublisher(created);
        assertEquals("Spanish", publishers.getPublisher(created.getPublisherID()).getPublisherLanguage());
        publishers.deletePublisher(created.getPublisherID());
        assertThrows(IllegalArgumentException.class, () -> publishers.getPublisher(created.getPublisherID()));
    }

    @Test
    void cannotDeleteAPublisherThatStillHasBooks() throws Exception {
        assertThrows(IllegalArgumentException.class, () -> new PublisherService().deletePublisher(1));
    }

    @Test
    void addUpdateAndDeleteAnAuthorAndRequireAPenName() throws Exception {
        AuthorService authors = new AuthorService();
        assertThrows(IllegalArgumentException.class, () -> authors.createAuthor("No", "Pen", " "));

        Author created = authors.createAuthor("Test", "Writer", "T. Writer");
        created.setPenName("T. W.");
        authors.updateAuthor(created);
        assertEquals("T. W.", authors.getAuthor(created.getAuthorID()).getPenName());
        authors.deleteAuthor(created.getAuthorID());
        assertThrows(IllegalArgumentException.class, () -> authors.getAuthor(created.getAuthorID()));
    }

    @Test
    void addUpdateAndDeleteABook() throws Exception {
        BookService books = new BookService();
        Book created = books.createBook("Temporary Notes", 9.99f, "Fiction", 2, "9780000000099", "Available", 1);
        created.setBookStatus("Pre-ordered");
        books.updateBook(created);
        assertEquals("Pre-ordered", books.getBook(created.getBookID()).getBookStatus());
        books.adjustQuantity(created.getBookID(), 1);
        assertEquals(3, books.getBook(created.getBookID()).getQuantity());
        books.deleteBook(created.getBookID());
        assertThrows(IllegalArgumentException.class, () -> books.getBook(created.getBookID()));
    }

    @Test
    void linkAndUnlinkAnAuthor() throws Exception {
        BookService books = new BookService();
        BookAuthorsService links = new BookAuthorsService(books, new AuthorService());
        Book created = books.createBook("Linked Notes", 8.00f, "Fiction", 1, "9780000000088", "Available", 1);
        links.addAuthor(created.getBookID(), 15);
        List<Author> authors = links.getAuthorsForBook(created.getBookID());
        assertEquals(1, authors.size());
        assertEquals(15, authors.get(0).getAuthorID());
        links.removeAuthor(created.getBookID(), 15);
        assertTrue(links.getAuthorsForBook(created.getBookID()).isEmpty());
        books.deleteBook(created.getBookID());
    }

    @Test
    void placeUpdateCancelAndDeleteAnOrder() throws Exception {
        BookService books = new BookService();
        OrderService orders = new OrderService();
        int before = books.getBook(6).getQuantity();

        Order order = orders.placeOrder(21, "1 Test Street, San Jose, CA",
                List.of(new OrderItems(0, 6, 1)));
        assertEquals(before - 1, books.getBook(6).getQuantity());
        assertEquals(1, orders.getOrderItems(order.getOrderID()).size());

        orders.updateShippingAddress(order.getOrderID(), "2 Test Street, San Jose, CA");
        assertEquals("2 Test Street, San Jose, CA", orders.getOrder(order.getOrderID()).getShippingAddress());

        orders.updateOrderStatus(order.getOrderID(), Order.SHIPPED);
        assertEquals(Order.SHIPPED, orders.getOrder(order.getOrderID()).getOrderStatus());
        assertThrows(IllegalArgumentException.class, () -> orders.cancelOrder(order.getOrderID()));

        orders.deleteOrder(order.getOrderID());
        books.adjustQuantity(6, 1);
        assertEquals(before, books.getBook(6).getQuantity());
        assertThrows(IllegalArgumentException.class, () -> orders.getOrder(order.getOrderID()));
    }

    @Test
    void cancelAPendingOrderAndReturnTheStock() throws Exception {
        BookService books = new BookService();
        OrderService orders = new OrderService();
        int before = books.getBook(1).getQuantity();
        Order order = orders.placeOrder(21, "1 Test Street, San Jose, CA",
                List.of(new OrderItems(0, 1, 1)));
        orders.cancelOrder(order.getOrderID());
        assertEquals(Order.CANCELED, orders.getOrder(order.getOrderID()).getOrderStatus());
        assertEquals(before, books.getBook(1).getQuantity());
        orders.deleteOrder(order.getOrderID());
    }

    @Test
    void reviewAPurchasedBookAndRejectABookThatWasNotOrdered() throws Exception {
        ReviewService reviews = new ReviewService(new BookService(), new UserService());
        assertThrows(IllegalArgumentException.class,
                () -> reviews.createReview(21, 15, 4, "I have not ordered this."));

        Review created = reviews.createReview(21, 6, 5, "Ordered, so this review is allowed.");
        created.setReviewMessage("Updated after the purchase.");
        reviews.updateReview(created);
        assertEquals("Updated after the purchase.", reviews.getReview(created.getReviewID()).getReviewMessage());
        reviews.deleteReview(created.getReviewID());
        int id = created.getReviewID();
        assertThrows(IllegalArgumentException.class, () -> reviews.getReview(id));
    }

    private static int count(String table) throws Exception {
        return countWhere(table, "1 = 1");
    }

    private static int countWhere(String table, String where) throws Exception {
        try (Connection conn = Database.getConnection();
                Statement statement = conn.createStatement();
                ResultSet rows = statement.executeQuery("select count(*) from " + table + " where " + where)) {
            rows.next();
            return rows.getInt(1);
        }
    }
}
