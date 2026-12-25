package com.shopflow.payment;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RefundPayoutServiceTest {

    private final RefundPayoutService service = new RefundPayoutService((id, amount) -> true);

    @Test
    void instantly_approved_refunds_are_paid_out_at_once() {
        assertEquals(PayoutStatus.RELEASED,
                service.release(new RefundPayout("r-1", "o-1", new BigDecimal("500"), false, true)));
    }

    @Test
    void other_payouts_wait_for_a_manager() {
        assertEquals(PayoutStatus.HELD_FOR_APPROVAL,
                service.release(new RefundPayout("r-2", "o-2", new BigDecimal("500"), false)));
        assertEquals(PayoutStatus.RELEASED,
                service.release(new RefundPayout("r-2", "o-2", new BigDecimal("500"), true)));
    }

    @Test
    void instant_flag_is_ignored_at_2000_or_more() {
        assertEquals(PayoutStatus.HELD_FOR_APPROVAL,
                service.release(new RefundPayout("r-3", "o-3", new BigDecimal("2000"), false, true)));
    }
}
