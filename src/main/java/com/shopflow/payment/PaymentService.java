package com.shopflow.payment;

import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class PaymentService {

    /** A failed payment is tried at most 3 times in total, timeouts included. */
    static final int MAX_ATTEMPTS = 3;
    static final Duration FIRST_WAIT = Duration.ofSeconds(1);

    private final PaymentGateway gateway;
    private final CustomerNotifier notifier;
    private final Backoff backoff;

    public PaymentService(PaymentGateway gateway, CustomerNotifier notifier, Backoff backoff) {
        this.gateway = gateway;
        this.notifier = notifier;
        this.backoff = backoff;
    }

    /** One-step payment: returning customers go straight to the gateway. */
    public PaymentStatus pay(Order order) {
        if (!order.returningCustomer() && !order.cardVerified()) {
            return PaymentStatus.VERIFICATION_REQUIRED;
        }
        Duration wait = FIRST_WAIT;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                if (gateway.charge(order.id(), order.amount())) {
                    return PaymentStatus.PAID;
                }
            } catch (GatewayTimeoutException e) {
                if (attempt < MAX_ATTEMPTS) {
                    backoff.pause(wait);
                    wait = wait.multipliedBy(2);
                }
            }
        }
        notifier.paymentFailed(order);
        return PaymentStatus.PAYMENT_FAILED;
    }
}
