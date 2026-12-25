package com.shopflow.payment;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentControllerTest {

    private final ReceiptStore receipts = new ReceiptStore();
    private final PaymentController controller = new PaymentController(
            new PaymentService((id, amount) -> true, (order, message) -> { }, new ApprovalService(), d -> { }), receipts);

    @Test
    void post_payments_still_returns_just_the_status() {
        PaymentStatus status = controller.pay(new Order("o-1", "c-1", new BigDecimal("900"), true, false, 0, false, "4111111111111234"));
        assertEquals(PaymentStatus.PAID, status);
    }

    @Test
    void the_receipt_has_the_transaction_id_and_last_4_digits() {
        controller.pay(new Order("o-2", "c-1", new BigDecimal("900"), true, false, 0, false, "4111111111111234"));

        PaymentResult receipt = controller.receipt("o-2").getBody();
        assertEquals("txn-o-2", receipt.transactionId());
        assertEquals("1234", receipt.cardLast4());
        assertEquals(404, controller.receipt("missing").getStatusCode().value());
    }
}
