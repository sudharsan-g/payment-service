package com.shopflow.payment;

import java.time.Instant;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService payments;

    public PaymentController(PaymentService payments) {
        this.payments = payments;
    }

    @PostMapping
    public PaymentStatus pay(@RequestBody Order order) {
        return payments.pay(order);
    }

    /** When the order was charged, for the order confirmation page; 404 until it is paid. */
    @GetMapping("/{orderId}/paid-at")
    public ResponseEntity<Instant> paidAt(@PathVariable String orderId) {
        return ResponseEntity.of(payments.paidAt(orderId));
    }
}
