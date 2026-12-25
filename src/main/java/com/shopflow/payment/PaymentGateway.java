package com.shopflow.payment;

import java.math.BigDecimal;

public interface PaymentGateway {
    /** @return true when the charge went through */
    boolean charge(String orderId, BigDecimal amount);

    /** The gateway's error code for the last failed charge of this order, e.g. "05 DO_NOT_HONOUR". */
    default String lastErrorCode(String orderId) {
        return null;
    }
}
