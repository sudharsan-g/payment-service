package com.shopflow.payment;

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

    /** Returns the payment details the confirmation page needs, not just the status. */
    @PostMapping
    public PaymentResult pay(@RequestBody Order order) {
        return PaymentResult.of(order, payments.pay(order));
    }
}
