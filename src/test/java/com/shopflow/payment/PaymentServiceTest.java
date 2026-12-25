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
                notifier, new ApprovalService(), recordWait);

        PaymentStatus status = service.pay(new Order("o-1", "c-1", new BigDecimal("1200"), true, false));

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
        }, notifier, new ApprovalService(), recordWait);

        assertEquals(PaymentStatus.PAYMENT_FAILED,
                service.pay(new Order("o-4", "c-1", new BigDecimal("900"), true, false)));
        assertEquals(3, calls.get());
        assertEquals(List.of(Duration.ofSeconds(1), Duration.ofSeconds(2)), waits);
    }

    @Test
    void orders_over_50000_wait_for_manager_approval() {
        AtomicInteger calls = new AtomicInteger();
        PaymentService service = new PaymentService((id, amount) -> { calls.incrementAndGet(); return true; },
                notifier, new ApprovalService(), recordWait);

        assertEquals(PaymentStatus.AWAITING_APPROVAL,
                service.pay(new Order("o-2", "c-1", new BigDecimal("50001"), true, false)));
        assertEquals(0, calls.get());
        assertEquals(PaymentStatus.PAID,
                service.pay(new Order("o-3", "c-1", new BigDecimal("50001"), true, true)));
    }
}
