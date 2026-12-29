package com.shopflow.payment;

import java.math.BigDecimal;

/**
 * A refund to pay back. {@code instantlyApproved} is set by refund-service for refunds under 2,000
 * that it approved without a manager (REF-8). {@code approvedBy} is the manager who approved it, if any.
 */
public record RefundPayout(String refundId, String orderId, BigDecimal amount, boolean managerApproved,
                           boolean instantlyApproved, String approvedBy) {

    public RefundPayout(String refundId, String orderId, BigDecimal amount, boolean managerApproved,
                        boolean instantlyApproved) {
        this(refundId, orderId, amount, managerApproved, instantlyApproved, null);
    }

    public RefundPayout(String refundId, String orderId, BigDecimal amount, boolean managerApproved) {
        this(refundId, orderId, amount, managerApproved, false, null);
    }
}
