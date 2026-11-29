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

import com.project.bookstore.entity.Order;
import com.project.bookstore.entity.OrderItems;
import com.project.bookstore.service.OrderService;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    public record PlaceOrderRequest(int userID, String shippingAddress, List<OrderItems> items) {}
    public record AddressRequest(String shippingAddress) {}
    public record StatusRequest(String status) {}

    @PostMapping
    public Order placeOrder(@RequestBody PlaceOrderRequest body) throws SQLException {
        return orderService.placeOrder(body.userID(), body.shippingAddress(), body.items());
    }

    @GetMapping
    public List<Order> getAllOrders() throws SQLException {
        return orderService.getAllOrders();
    }

    @GetMapping("/user/{userID}")
    public List<Order> getOrdersByUser(@PathVariable int userID) throws SQLException {
        return orderService.getOrdersByUser(userID);
    }

    @GetMapping("/{orderID}")
    public Order getOrder(@PathVariable int orderID) throws SQLException {
        return orderService.getOrder(orderID);
    }

    @GetMapping("/{orderID}/items")
    public List<OrderItems> getOrderItems(@PathVariable int orderID) throws SQLException {
        return orderService.getOrderItems(orderID);
    }

    @PutMapping("/{orderID}/address")
    public Order updateShippingAddress(@PathVariable int orderID, @RequestBody AddressRequest body)
            throws SQLException {
        return orderService.updateShippingAddress(orderID, body.shippingAddress());
    }

    @PutMapping("/{orderID}/status")
    public Order updateOrderStatus(@PathVariable int orderID, @RequestBody StatusRequest body)
            throws SQLException {
        return orderService.updateOrderStatus(orderID, body.status());
    }

    @PostMapping("/{orderID}/cancel")
    public Order cancelOrder(@PathVariable int orderID) throws SQLException {
        return orderService.cancelOrder(orderID);
    }

    @DeleteMapping("/{orderID}")
    public void deleteOrder(@PathVariable int orderID) throws SQLException {
        orderService.deleteOrder(orderID);
    }
}
