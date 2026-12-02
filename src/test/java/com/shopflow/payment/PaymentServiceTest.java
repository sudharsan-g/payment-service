package com.shopflow.payment;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentServiceTest {

    @Test
    void gives_up_after_max_attempts() {
        AtomicInteger calls = new AtomicInteger();
        PaymentService service = new PaymentService((id, amount) -> { calls.incrementAndGet(); return false; });

        PaymentStatus status = service.pay(new Order("o-1", "c-1", new BigDecimal("1200"), true));

        assertEquals(PaymentStatus.FAILED, status);
        assertEquals(5, calls.get());
    }
}
