package com.shopflow.payment;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RefundPayoutServiceTest {

    private final RefundPayoutService service = new RefundPayoutService((id, amount) -> true);

    @Test
    void holds_every_payout_until_a_manager_approves() {
        assertEquals(PayoutStatus.HELD_FOR_APPROVAL,
                service.release(new RefundPayout("r-1", "o-1", new BigDecimal("500"), false)));
        assertEquals(PayoutStatus.RELEASED,
                service.release(new RefundPayout("r-1", "o-1", new BigDecimal("500"), true)));
    }
}
