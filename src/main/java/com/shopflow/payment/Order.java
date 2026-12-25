package com.shopflow.payment;

import java.math.BigDecimal;

public record Order(String id, String customerId, BigDecimal amount, boolean cardVerified, boolean managerApproved) {
}
