package com.shopflow.payment;

import java.math.BigDecimal;

public record RefundPayout(String refundId, String orderId, BigDecimal amount, boolean managerApproved) {
}
