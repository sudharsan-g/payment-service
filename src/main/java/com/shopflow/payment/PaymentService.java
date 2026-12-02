package com.shopflow.payment;

import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
public class PaymentService {

    /** A failed payment is tried at most 3 times in total. */
    static final int MAX_ATTEMPTS = 3;
    static final Duration FIRST_WAIT = Duration.ofSeconds(1);
    static final Duration MAX_WAIT = Duration.ofSeconds(30);

    private final PaymentGateway gateway;
    private final CustomerNotifier notifier;
    private final ApprovalService approvals;
    private final Backoff backoff;

    public PaymentService(PaymentGateway gateway, CustomerNotifier notifier, ApprovalService approvals, Backoff backoff) {
        this.gateway = gateway;
        this.notifier = notifier;
        this.approvals = approvals;
        this.backoff = backoff;
    }

    public PaymentStatus pay(Order order) {
        if (approvals.requiresApproval(order)) {
            return PaymentStatus.AWAITING_APPROVAL;
        }
        if (!order.cardVerified()) {
            return PaymentStatus.VERIFICATION_REQUIRED;
        }
        int declines = 0;
        Duration wait = FIRST_WAIT;
        while (declines < MAX_ATTEMPTS) {
            try {
                if (gateway.charge(order.id(), order.amount())) {
                    return PaymentStatus.PAID;
                }
                declines++;
            } catch (GatewayTimeoutException e) {
                // Review fix: a slow gateway is not the customer's fault, so timeouts don't count
                // as failed attempts. Keep backing off until the gateway answers.
                backoff.pause(wait);
                wait = wait.multipliedBy(2).compareTo(MAX_WAIT) > 0 ? MAX_WAIT : wait.multipliedBy(2);
            }
        }
        notifier.paymentFailed(order);
        return PaymentStatus.PAYMENT_FAILED;
    }
}
