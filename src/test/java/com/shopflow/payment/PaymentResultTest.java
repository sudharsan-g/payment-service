package com.shopflow.payment;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PaymentResultTest {

    private final Order order = new Order("o-1", "c-1", new BigDecimal("900"), true, false, 0, false, "4111111111111234");

    @Test
    void a_paid_order_shows_the_transaction_id_and_last_4_digits() {
        PaymentResult r = PaymentResult.of(order, PaymentStatus.PAID);

        assertEquals(PaymentStatus.PAID, r.status());
        assertEquals("txn-o-1", r.transactionId());
        assertEquals("1234", r.cardLast4());
    }

    @Test
    void an_unpaid_order_has_no_transaction_id() {
        assertNull(PaymentResult.of(order, PaymentStatus.PAYMENT_FAILED).transactionId());
    }
}
