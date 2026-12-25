package com.shopflow.payment;

/** Why a payment failed, in words the customer understands. */
public enum FailureReason {
    DECLINED("Your bank declined the payment. Please try another card."),
    TIMEOUT("We could not reach your bank in time. Please try again in a few minutes."),
    VERIFICATION_NEEDED("Your card needs to be verified before we can take the payment.");

    private final String message;

    FailureReason(String message) {
        this.message = message;
    }

    public String message() {
        return message;
    }
}
