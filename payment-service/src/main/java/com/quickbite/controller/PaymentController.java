package com.quickbite.controller;

import com.quickbite.entity.*;
import com.quickbite.repository.PaymentRepository;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {
    private final PaymentRepository repo;

    public PaymentController(PaymentRepository repo) {
        this.repo = repo;
    }

    @PostMapping("/order/{orderId}")
    public Payment pay(@PathVariable Long orderId,
                       @RequestParam Double amount,
                       @RequestParam PaymentMethod paymentMethod) {
        if (repo.existsByOrderId(orderId)) {
            throw new RuntimeException("Payment already exists for order " + orderId);
        }
        Payment p = new Payment();
        p.setOrderId(orderId);
        p.setAmount(amount);
        p.setPaymentMethod(paymentMethod);
        p.setStatus(PaymentStatus.SUCCESS);
        p.setTransactionId((paymentMethod == PaymentMethod.COD ? "COD-" : "TXN-") + UUID.randomUUID());
        p.setPaymentDate(LocalDateTime.now());
        return repo.save(p);
    }

    @GetMapping("/order/{orderId}")
    public Payment get(@PathVariable Long orderId) {
        return repo.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }
}
