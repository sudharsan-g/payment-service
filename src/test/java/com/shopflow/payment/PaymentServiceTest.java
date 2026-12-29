package com.shopflow.payment;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentServiceTest {

    private final List<String> notified = new ArrayList<>();
    private final List<String> messages = new ArrayList<>();
    private final CustomerNotifier notifier = (order, message) -> { notified.add(order.id()); messages.add(message); };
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
    void returning_customers_pay_with_a_saved_verified_card_without_verifying_again() {
        PaymentService service = new PaymentService((id, amount) -> true, notifier, new ApprovalService(), recordWait);

        assertEquals(PaymentStatus.PAID,
                service.pay(new Order("o-5", "c-9", new BigDecimal("900"), false, false, 4, true)));
        assertEquals(PaymentStatus.VERIFICATION_REQUIRED,
                service.pay(new Order("o-6", "c-9", new BigDecimal("900"), false, false, 4, false)));
        assertEquals(PaymentStatus.VERIFICATION_REQUIRED,
                service.pay(new Order("o-7", "c-2", new BigDecimal("900"), false, false, 1, true)));
    }

    @Test
    void records_when_a_paid_order_was_charged() {
        PaymentService service = new PaymentService((id, amount) -> true, notifier, new ApprovalService(), recordWait);
        service.clock = Clock.fixed(Instant.parse("2027-01-08T10:15:30Z"), ZoneOffset.UTC);

        assertEquals(PaymentStatus.PAID, service.pay(new Order("o-8", "c-9", new BigDecimal("1200"), true, false)));
        assertEquals(Optional.of(Instant.parse("2027-01-08T10:15:30Z")), service.paidAt("o-8"));
    }

    @Test
    void an_unpaid_order_has_no_paid_time() {
        PaymentService service = new PaymentService((id, amount) -> false, notifier, new ApprovalService(), recordWait);

        assertEquals(PaymentStatus.PAYMENT_FAILED, service.pay(new Order("o-9", "c-9", new BigDecimal("1200"), true, false)));
        assertEquals(Optional.empty(), service.paidAt("o-9"));
    }

    @Test
    void the_customer_is_told_why_the_payment_failed() {
        PaymentService declined = new PaymentService((id, amount) -> false, notifier, new ApprovalService(), recordWait);
        declined.pay(new Order("o-9", "c-1", new BigDecimal("900"), true, false));

        PaymentService slow = new PaymentService((id, amount) -> { throw new GatewayTimeoutException("slow"); },
                notifier, new ApprovalService(), recordWait);
        slow.pay(new Order("o-10", "c-1", new BigDecimal("900"), true, false));

        assertEquals(List.of(FailureReason.DECLINED.message(), FailureReason.TIMEOUT.message()), messages);
    }

    @Test
    void the_gateway_code_is_added_for_support() {
        PaymentGateway gateway = new PaymentGateway() {
            public boolean charge(String orderId, BigDecimal amount) { return false; }
            public String lastErrorCode(String orderId) { return "05 DO_NOT_HONOUR"; }
        };
        new PaymentService(gateway, notifier, new ApprovalService(), recordWait)
                .pay(new Order("o-11", "c-1", new BigDecimal("900"), true, false));

        assertEquals(List.of(FailureReason.DECLINED.message() + " (gateway code: 05 DO_NOT_HONOUR)"), messages);
    }
}
