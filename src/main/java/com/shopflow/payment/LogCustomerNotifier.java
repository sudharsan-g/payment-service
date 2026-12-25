package com.shopflow.payment;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Sends the "your payment failed" message. Logs it for now; the SMS/email sender plugs in here. */
@Component
public class LogCustomerNotifier implements CustomerNotifier {
    private static final Logger log = LoggerFactory.getLogger(LogCustomerNotifier.class);

    @Override
    public void paymentFailed(Order order, String message) {
        log.info("Notify customer {}: payment for order {} failed. {}", order.customerId(), order.id(), message);
    }
}
