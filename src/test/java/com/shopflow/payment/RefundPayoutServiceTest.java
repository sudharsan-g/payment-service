package com.shopflow.payment;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RefundPayoutServiceTest {

    private final RefundPayoutService service = new RefundPayoutService((id, amount) -> true);

    @Test
    void payouts_wait_for_a_manager() {
        assertEquals(PayoutStatus.HELD_FOR_APPROVAL,
                service.release(new RefundPayout("r-2", "o-2", new BigDecimal("500"), false)));
        assertEquals(PayoutStatus.RELEASED,
                service.release(new RefundPayout("r-2", "o-2", new BigDecimal("500"), true, false, "Meera Iyer")));
    }

    @Test
    void records_the_manager_who_approved_the_payout() {
        service.release(new RefundPayout("r-4", "o-4", new BigDecimal("3500"), true, false, "Meera Iyer"));

        assertEquals(Optional.of("Meera Iyer"), service.approver("o-4"));
    }

    @Test
    void records_instant_for_an_instantly_approved_refund() {
        service.release(new RefundPayout("r-5", "o-5", new BigDecimal("500"), true, true, "Meera Iyer"));

        assertEquals(Optional.of("instant"), service.approver("o-5"));
    }

    @Test
    void a_payout_not_released_has_no_approver() {
        service.release(new RefundPayout("r-6", "o-6", new BigDecimal("500"), false, true));

        assertEquals(Optional.empty(), service.approver("o-6"));
    }
}
