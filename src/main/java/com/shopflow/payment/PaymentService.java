package com.shopflow.payment;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class PaymentService {

    /** A failed payment is tried at most 3 times in total, timeouts included. */
    static final int MAX_ATTEMPTS = 3;
    static final Duration FIRST_WAIT = Duration.ofSeconds(1);

    private final PaymentGateway gateway;
    private final CustomerNotifier notifier;
    private final Backoff backoff;
    private final Map<String, Instant> paidAt = new ConcurrentHashMap<>();
    Clock clock = Clock.systemUTC();

    // Approval for big orders is handled at checkout now, so payment no longer needs ApprovalService.
    public PaymentService(PaymentGateway gateway, CustomerNotifier notifier, ApprovalService approvals, Backoff backoff) {
        this.gateway = gateway;
        this.notifier = notifier;
        this.backoff = backoff;
    }

    /**
     * One-step payment for returning customers: a saved card verified before needs no new
     * verification. Records when a paid order was charged.
     */
    public PaymentStatus pay(Order order) {
        if (!order.verifiedCard()) {
            return PaymentStatus.VERIFICATION_REQUIRED;
        }
        Duration wait = FIRST_WAIT;
        FailureReason reason = FailureReason.DECLINED;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                if (gateway.charge(order.id(), order.amount())) {
                    paidAt.put(order.id(), clock.instant());
                    return PaymentStatus.PAID;
                }
                reason = FailureReason.DECLINED;
            } catch (GatewayTimeoutException e) {
                reason = FailureReason.TIMEOUT;
                if (attempt < MAX_ATTEMPTS) {
                    backoff.pause(wait); // 1 s before the 2nd attempt, 2 s before the 3rd
                    wait = wait.multipliedBy(2);
                }
            }
        }
        notifier.paymentFailed(order, failureMessage(order, reason));
        return PaymentStatus.PAYMENT_FAILED;
    }

    /** When the order's payment was charged; empty until it is paid. */
    public Optional<Instant> paidAt(String orderId) {
        return Optional.ofNullable(paidAt.get(orderId));
    }

    /** The plain-words reason, plus the gateway's code so support can look the case up. */
    String failureMessage(Order order, FailureReason reason) {
        String code = gateway.lastErrorCode(order.id());
        return code == null ? reason.message() : reason.message() + " (gateway code: " + code + ")";
    }
}
