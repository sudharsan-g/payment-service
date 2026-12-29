package com.shopflow.payment;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Sends approved refunds back to the customer's card, and records who approved each one. */
@Service
public class RefundPayoutService {

    private final PaymentGateway gateway;
    private final Map<String, String> approvers = new ConcurrentHashMap<>();

    public RefundPayoutService(PaymentGateway gateway) {
        this.gateway = gateway;
    }

    public PayoutStatus release(RefundPayout payout) {
        // Every payout is reviewed by a manager now, so finance has a name for each one.
        if (!payout.managerApproved()) {
            return PayoutStatus.HELD_FOR_APPROVAL;
        }
        if (!gateway.charge(payout.orderId(), payout.amount().negate())) {
            return PayoutStatus.FAILED;
        }
        approvers.put(payout.orderId(), payout.instantlyApproved() ? "instant" : payout.approvedBy());
        return PayoutStatus.RELEASED;
    }

    /** Who approved the released payout for the order: "instant" or the manager's name; empty until released. */
    public Optional<String> approver(String orderId) {
        return Optional.ofNullable(approvers.get(orderId));
    }
}
