package com.mtn.payment.controller;

import com.mtn.payment.dto.PaymentRequest;
import com.mtn.payment.dto.PaymentResponse;
import com.mtn.payment.model.Transaction;
import com.mtn.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * ============================================================
 * PAYMENT CONTROLLER
 * ============================================================
 * This is the "front door" of the Payment Service.
 * It receives HTTP requests and passes them to PaymentService.
 *
 * Endpoints:
 *   POST /payments/process                     → process a payment
 *   GET  /payments/history?phoneNumber={phone} → see payment history for a number
 *   GET  /payments/{ref}                       → look up one specific transaction
 *   GET  /payments/health                      → check if this service is running
 * ============================================================
 */
@RestController
@RequestMapping("/payments")
public class PaymentController {

    // PaymentService is injected by Spring through the constructor below.
    // We declare it as "final" so it cannot accidentally be changed after construction.
    private final PaymentService paymentService;

    /**
     * Constructor injection — Spring sees this constructor and automatically
     * provides the PaymentService bean. This replaces @RequiredArgsConstructor.
     */
    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    /**
     * POST /payments/process
     *
     * Called by ussd-service when a user confirms a purchase.
     * Returns SUCCESS or FAILED with transaction details.
     *
     * Example request body:
     * {
     *   "phoneNumber": "+250780000000",
     *   "productId":   5,
     *   "productName": "1GB Data Bundle",
     *   "amount":      1000.00,
     *   "description": "USSD *140# purchase"
     * }
     */
    @PostMapping("/process")
    public ResponseEntity<PaymentResponse> processPayment(
            @Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.processPayment(request);
        return ResponseEntity.ok(response);
    }

    /**
     * GET /payments/history?phoneNumber=+250780000000
     *
     * Returns all transactions for a phone number, newest first.
     * Useful for showing a customer their full purchase history.
     */
    @GetMapping("/history")
    public ResponseEntity<List<Transaction>> getHistory(
            @RequestParam String phoneNumber) {
        return ResponseEntity.ok(paymentService.getTransactionHistory(phoneNumber));
    }

    /**
     * GET /payments/{ref}
     *
     * Look up one transaction by its reference number.
     * Example: GET /payments/TXN-20241118-000001
     */
    @GetMapping("/{ref}")
    public ResponseEntity<Transaction> getByRef(@PathVariable String ref) {
        return ResponseEntity.ok(paymentService.getTransactionByRef(ref));
    }

    /**
     * GET /payments/health
     *
     * Quick check to confirm the Payment Service is up and running.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "Payment Service is running on port 8083 ✅"
        ));
    }
}
