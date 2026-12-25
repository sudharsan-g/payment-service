package com.shopflow.payment;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/** Sends approved refunds back to the customer's card. */
@Service
public class RefundPayoutService {

    /** Same limit refund-service uses for instant approval. */
    static final BigDecimal INSTANT_LIMIT = new BigDecimal("2000");

    private final PaymentGateway gateway;

    public RefundPayoutService(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    public PayoutStatus release(RefundPayout payout) {
        // Instantly approved refunds under 2,000 are paid out at once; everything else waits for a manager.
        boolean instant = payout.instantlyApproved() && payout.amount().compareTo(INSTANT_LIMIT) < 0;
        if (!instant && !payout.managerApproved()) {
            return PayoutStatus.HELD_FOR_APPROVAL;
        }
        return gateway.charge(payout.orderId(), payout.amount().negate()) ? PayoutStatus.RELEASED : PayoutStatus.FAILED;
    }
}
