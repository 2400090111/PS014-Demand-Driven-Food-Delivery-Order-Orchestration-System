package com.quickbite.controller;

import com.quickbite.dto.*;
import com.quickbite.entity.*;
import com.quickbite.repository.OrderRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderRepository repo;
    private final RestClient.Builder restClientBuilder;

    public OrderController(OrderRepository repo, RestClient.Builder restClientBuilder) {
        this.repo = repo;
        this.restClientBuilder = restClientBuilder;
    }

    @PostMapping
    public Order create(@RequestHeader("X-User-Id") Long customerId,
                        @RequestBody CreateOrderRequest request) {
        if (request.restaurantId() == null || request.amount() == null || request.amount() <= 0
                || request.deliveryAddress() == null || request.deliveryAddress().isBlank()) {
            throw new IllegalArgumentException("restaurantId, positive amount and deliveryAddress are required");
        }
        Order order = new Order();
        order.setCustomerId(customerId);
        order.setRestaurantId(request.restaurantId());
        order.setAmount(request.amount());
        order.setDeliveryAddress(request.deliveryAddress());
        order.setStatus(OrderStatus.PAYMENT_PENDING);
        return repo.save(order);
    }

    @PostMapping("/{orderId}/pay")
    public Object pay(@RequestHeader("X-User-Id") Long customerId,
                      @PathVariable Long orderId,
                      @RequestBody PaymentRequest request) {
        Order order = repo.findById(orderId).orElseThrow(() -> new RuntimeException("Order not found"));
        if (!order.getCustomerId().equals(customerId)) throw new RuntimeException("Not your order");
        if (order.getStatus() != OrderStatus.PAYMENT_PENDING) {
            throw new RuntimeException("Order is not waiting for payment");
        }

        String method = request.paymentMethod() == null ? "UPI" : request.paymentMethod().toUpperCase();
        Object payment = restClientBuilder.build()
                .post()
                .uri("http://payment-service/api/payments/order/{id}?amount={amount}&paymentMethod={method}",
                        orderId, order.getAmount(), method)
                .retrieve()
                .body(Object.class);

        order.setStatus(OrderStatus.PAID);
        repo.save(order);
        return payment;
    }

    @GetMapping
    public List<Order> all() {
        return repo.findAll();
    }

    @GetMapping("/my")
    public List<Order> myOrders(@RequestHeader("X-User-Id") Long customerId) {
        return repo.findByCustomerId(customerId);
    }

    @GetMapping("/{id}")
    public Order get(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() -> new RuntimeException("Order not found"));
    }

    @PatchMapping("/{id}/status")
    public Order updateStatus(@PathVariable Long id, @RequestBody StatusRequest request) {
        Order order = repo.findById(id).orElseThrow(() -> new RuntimeException("Order not found"));
        OrderStatus newStatus;
        try {
            newStatus = OrderStatus.valueOf(request.status().toUpperCase());
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid status");
        }
        if (newStatus != OrderStatus.ACCEPTED && newStatus != OrderStatus.REJECTED
                && newStatus != OrderStatus.PREPARING && newStatus != OrderStatus.OUT_FOR_DELIVERY
                && newStatus != OrderStatus.DELIVERED) {
            throw new IllegalArgumentException("Unsupported restaurant status");
        }
        order.setStatus(newStatus);
        return repo.save(order);
    }
}
