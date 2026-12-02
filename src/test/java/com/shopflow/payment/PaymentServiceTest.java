package com.shopflow.payment;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentServiceTest {

    private final List<String> notified = new ArrayList<>();
    private final CustomerNotifier notifier = order -> notified.add(order.id());
    private final List<Duration> waits = new ArrayList<>();
    private final Backoff recordWait = waits::add;

    @Test
    void marks_payment_failed_and_notifies_after_three_attempts() {
        AtomicInteger calls = new AtomicInteger();
        PaymentService service = new PaymentService((id, amount) -> { calls.incrementAndGet(); return false; },
                notifier, recordWait);

        PaymentStatus status = service.pay(new Order("o-1", "c-1", new BigDecimal("1200"), true, false, 0));

        assertEquals(PaymentStatus.PAYMENT_FAILED, status);
        assertEquals(3, calls.get());
        assertEquals(List.of("o-1"), notified);
    }

    @Test
    void timeouts_back_off_1s_then_2s_and_still_stop_at_three_attempts() {
        AtomicInteger calls = new AtomicInteger();
        PaymentService service = new PaymentService((id, amount) -> {
            calls.incrementAndGet();
            throw new GatewayTimeoutException("slow");
        }, notifier, recordWait);

        assertEquals(PaymentStatus.PAYMENT_FAILED,
                service.pay(new Order("o-4", "c-1", new BigDecimal("900"), true, false, 0)));
        assertEquals(3, calls.get());
        assertEquals(List.of(Duration.ofSeconds(1), Duration.ofSeconds(2)), waits);
    }

    @Test
    void returning_customers_skip_card_re_verification() {
        PaymentService service = new PaymentService((id, amount) -> true, notifier, recordWait);

        assertEquals(PaymentStatus.PAID,
                service.pay(new Order("o-5", "c-9", new BigDecimal("75000"), false, false, 4)));
        assertEquals(PaymentStatus.VERIFICATION_REQUIRED,
                service.pay(new Order("o-6", "c-2", new BigDecimal("900"), false, false, 1)));
    }
}
