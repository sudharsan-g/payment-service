package com.shopflow.payment;

/** What the order confirmation page shows: the status, the transaction ID and the card's last 4 digits. */
public record PaymentResult(PaymentStatus status, String transactionId, String cardLast4) {

    static PaymentResult of(Order order, PaymentStatus status) {
        String transactionId = status == PaymentStatus.PAID ? "txn-" + order.id() : null;
        return new PaymentResult(status, transactionId, maskedLast4(order.cardLast4()));
    }

    /** Only ever the last 4 digits, never more of the card number. */
    static String maskedLast4(String digits) {
        if (digits == null || digits.length() < 4) {
            return null;
        }
        return digits.substring(digits.length() - 4);
    }
}
