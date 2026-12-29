package com.shopflow.payment;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/refund-payouts")
public class RefundPayoutController {

    private final RefundPayoutService payouts;

    public RefundPayoutController(RefundPayoutService payouts) {
        this.payouts = payouts;
    }

    @PostMapping
    public PayoutStatus release(@RequestBody RefundPayout payout) {
        return payouts.release(payout);
    }

    /** Who approved the order's refund payout, for finance; 404 until it is released. */
    @GetMapping("/{orderId}/approver")
    public ResponseEntity<String> approver(@PathVariable String orderId) {
        return ResponseEntity.of(payouts.approver(orderId));
    }
}
