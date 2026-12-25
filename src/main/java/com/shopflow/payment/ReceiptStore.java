package com.shopflow.payment;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/** Payment details per order, for the confirmation page. */
@Component
public class ReceiptStore {

    private final Map<String, PaymentResult> receipts = new ConcurrentHashMap<>();

    public void save(String orderId, PaymentResult receipt) {
        receipts.put(orderId, receipt);
    }

    public Optional<PaymentResult> find(String orderId) {
        return Optional.ofNullable(receipts.get(orderId));
    }
}
