package com.shopflow.payment;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class ApprovalService {

    /** Orders above this amount need a manager's approval before payment is taken. */
    static final BigDecimal APPROVAL_THRESHOLD = new BigDecimal("50000");

    public boolean requiresApproval(Order order) {
        return order.amount().compareTo(APPROVAL_THRESHOLD) > 0 && !order.managerApproved();
    }
}
