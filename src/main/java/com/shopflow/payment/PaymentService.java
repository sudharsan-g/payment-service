package com.shopflow.payment;

import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    /** A failed payment is tried at most 3 times in total. */
    static final int MAX_ATTEMPTS = 3;

    private final PaymentGateway gateway;
    private final CustomerNotifier notifier;

    public PaymentService(PaymentGateway gateway, CustomerNotifier notifier) {
        this.gateway = gateway;
        this.notifier = notifier;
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
        notifier.paymentFailed(order);
        return PaymentStatus.PAYMENT_FAILED;
    }
}
