package com.shopflow.payment;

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
    private final ReceiptStore receipts;

    public PaymentController(PaymentService payments, ReceiptStore receipts) {
        this.payments = payments;
        this.receipts = receipts;
    }

    /** Unchanged contract: returns the payment status. checkout-service reads it (CHK-11). */
    @PostMapping
    public PaymentStatus pay(@RequestBody Order order) {
        PaymentStatus status = payments.pay(order);
        receipts.save(order.id(), PaymentResult.of(order, status));
        return status;
    }

    /** New: the details the confirmation page shows. */
    @GetMapping("/{orderId}/receipt")
    public ResponseEntity<PaymentResult> receipt(@PathVariable String orderId) {
        return receipts.find(orderId).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }
}
