package com.shopflow.payment;

import java.math.BigDecimal;

public record Order(String id, String customerId, BigDecimal amount, boolean cardVerified,
                    boolean managerApproved, int paidOrderCount) {

    /** Customers with 3 or more paid orders. */
    public boolean returningCustomer() {
        return paidOrderCount >= 3;
    }
}
