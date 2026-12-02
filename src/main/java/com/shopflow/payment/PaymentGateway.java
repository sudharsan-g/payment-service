package com.shopflow.payment;

import java.math.BigDecimal;

public interface PaymentGateway {
    /** @return true when the charge went through */
    boolean charge(String orderId, BigDecimal amount);
}
