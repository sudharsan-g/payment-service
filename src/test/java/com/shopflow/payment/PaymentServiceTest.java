package com.shopflow.payment;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentServiceTest {

    private final List<String> notified = new ArrayList<>();
    private final CustomerNotifier notifier = order -> notified.add(order.id());

    @Test
    void marks_payment_failed_and_notifies_after_three_attempts() {
        AtomicInteger calls = new AtomicInteger();
        PaymentService service = new PaymentService((id, amount) -> { calls.incrementAndGet(); return false; }, notifier);

        PaymentStatus status = service.pay(new Order("o-1", "c-1", new BigDecimal("1200"), true));

        assertEquals(PaymentStatus.PAYMENT_FAILED, status);
        assertEquals(3, calls.get());
        assertEquals(List.of("o-1"), notified);
    }
}
