package com.shopflow.payment;

public interface CustomerNotifier {
    void paymentFailed(Order order, String message);
}
