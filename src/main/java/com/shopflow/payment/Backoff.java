package com.shopflow.payment;

import java.time.Duration;

public interface Backoff {
    void pause(Duration duration);
}
