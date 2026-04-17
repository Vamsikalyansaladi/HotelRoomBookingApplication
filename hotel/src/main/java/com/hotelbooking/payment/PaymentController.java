package com.hotelbooking.payment;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "*")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/initiate/{bookingId}")
    public Payment initiatePayment(@PathVariable Long bookingId) {
        return paymentService.initiatePayment(bookingId);
    }

    @PostMapping("/complete/{paymentId}")
    public Payment completePayment(@PathVariable Long paymentId) {
        return paymentService.completePayment(paymentId);
    }
}
