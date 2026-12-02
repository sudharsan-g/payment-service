package com.shopflow.payment;

import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    static final int MAX_ATTEMPTS = 5;

    private final PaymentGateway gateway;

    public PaymentService(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    public PaymentStatus pay(Order order) {
        if (!order.cardVerified()) {
            return PaymentStatus.VERIFICATION_REQUIRED;
        }
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            if (gateway.charge(order.id(), order.amount())) {
                return PaymentStatus.PAID;
            }
        }
        return PaymentStatus.FAILED;
    }
}
