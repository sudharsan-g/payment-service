package com.shopflow.payment;

import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class ThreadSleepBackoff implements Backoff {
    @Override
    public void pause(Duration duration) {
        try {
            Thread.sleep(duration.toMillis());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
