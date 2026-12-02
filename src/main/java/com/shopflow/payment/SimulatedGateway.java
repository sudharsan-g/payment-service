package com.shopflow.payment;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Stand-in for the real card gateway. */
@Component
public class SimulatedGateway implements PaymentGateway {
    @Override
    public boolean charge(String orderId, BigDecimal amount) {
        return true;
    }
}
