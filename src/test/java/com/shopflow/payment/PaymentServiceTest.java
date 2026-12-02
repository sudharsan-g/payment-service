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
    private final Backoff noWait = d -> { };

    @Test
    void marks_payment_failed_and_notifies_after_three_attempts() {
        AtomicInteger calls = new AtomicInteger();
        PaymentService service = new PaymentService((id, amount) -> { calls.incrementAndGet(); return false; },
                notifier, new ApprovalService(), noWait);

        PaymentStatus status = service.pay(new Order("o-1", "c-1", new BigDecimal("1200"), true, false));

        assertEquals(PaymentStatus.PAYMENT_FAILED, status);
        assertEquals(3, calls.get());
        assertEquals(List.of("o-1"), notified);
    }

    @Test
    void keeps_retrying_timeouts_until_gateway_answers() {
        AtomicInteger calls = new AtomicInteger();
        PaymentService service = new PaymentService((id, amount) -> {
            if (calls.incrementAndGet() < 6) throw new GatewayTimeoutException("slow");
            return true;
        }, notifier, new ApprovalService(), noWait);

        assertEquals(PaymentStatus.PAID, service.pay(new Order("o-4", "c-1", new BigDecimal("900"), true, false)));
        assertEquals(6, calls.get());
    }

    @Test
    void orders_over_50000_wait_for_manager_approval() {
        AtomicInteger calls = new AtomicInteger();
        PaymentService service = new PaymentService((id, amount) -> { calls.incrementAndGet(); return true; },
                notifier, new ApprovalService(), noWait);

        assertEquals(PaymentStatus.AWAITING_APPROVAL,
                service.pay(new Order("o-2", "c-1", new BigDecimal("50001"), true, false)));
        assertEquals(0, calls.get());
        assertEquals(PaymentStatus.PAID,
                service.pay(new Order("o-3", "c-1", new BigDecimal("50001"), true, true)));
    }
}
