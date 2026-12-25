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
    private final ApprovalService approvals;
    private final Backoff backoff;

    public PaymentService(PaymentGateway gateway, CustomerNotifier notifier, ApprovalService approvals, Backoff backoff) {
        this.gateway = gateway;
        this.notifier = notifier;
        this.approvals = approvals;
        this.backoff = backoff;
    }

    /**
     * One-step payment for returning customers: a saved card verified before needs no new
     * verification. Manager approval above 50,000 and card verification still apply to everyone.
     */
    public PaymentStatus pay(Order order) {
        if (approvals.requiresApproval(order)) {
            return PaymentStatus.AWAITING_APPROVAL;
        }
        if (!order.verifiedCard()) {
            return PaymentStatus.VERIFICATION_REQUIRED;
        }
        Duration wait = FIRST_WAIT;
        FailureReason reason = FailureReason.DECLINED;
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            try {
                if (gateway.charge(order.id(), order.amount())) {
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

    /** The plain-words reason, plus the gateway's code so support can look the case up. */
    String failureMessage(Order order, FailureReason reason) {
        String code = gateway.lastErrorCode(order.id());
        return code == null ? reason.message() : reason.message() + " (gateway code: " + code + ")";
    }
}
