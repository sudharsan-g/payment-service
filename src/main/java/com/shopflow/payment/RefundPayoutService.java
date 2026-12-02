package com.shopflow.payment;

import org.springframework.stereotype.Service;

/** Sends approved refunds back to the customer's card. */
@Service
public class RefundPayoutService {

    private final PaymentGateway gateway;

    public RefundPayoutService(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    public PayoutStatus release(RefundPayout payout) {
        // Every payout is held until a manager approves it.
        if (!payout.managerApproved()) {
            return PayoutStatus.HELD_FOR_APPROVAL;
        }
        return gateway.charge(payout.orderId(), payout.amount().negate()) ? PayoutStatus.RELEASED : PayoutStatus.FAILED;
    }
}
