package com.shopflow.payment;

import java.math.BigDecimal;

/**
 * {@code savedCardVerified}: the customer pays with a saved card that was verified on an earlier
 * order, so they don't have to verify it again.
 */
public record Order(String id, String customerId, BigDecimal amount, boolean cardVerified,
                    boolean managerApproved, int paidOrderCount, boolean savedCardVerified, String cardLast4) {

    public Order(String id, String customerId, BigDecimal amount, boolean cardVerified, boolean managerApproved) {
        this(id, customerId, amount, cardVerified, managerApproved, 0, false, null);
    }

    public Order(String id, String customerId, BigDecimal amount, boolean cardVerified, boolean managerApproved,
                 int paidOrderCount, boolean savedCardVerified) {
        this(id, customerId, amount, cardVerified, managerApproved, paidOrderCount, savedCardVerified, null);
    }

    /** Customers with 3 or more paid orders. */
    public boolean returningCustomer() {
        return paidOrderCount >= 3;
    }

    /** Verified now, or a returning customer paying with a saved card that was verified before. */
    public boolean verifiedCard() {
        return cardVerified || (returningCustomer() && savedCardVerified);
    }
}
