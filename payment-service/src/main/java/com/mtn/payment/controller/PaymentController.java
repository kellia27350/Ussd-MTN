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

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/process")
    public ResponseEntity<PaymentResponse> processPayment(
            @Valid @RequestBody PaymentRequest request) {
        PaymentResponse response = paymentService.processPayment(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/history")
    public ResponseEntity<List<Transaction>> getHistory(
            @RequestParam String phoneNumber) {
        return ResponseEntity.ok(paymentService.getTransactionHistory(phoneNumber));
    }

    @GetMapping("/{ref}")
    public ResponseEntity<Transaction> getByRef(@PathVariable String ref) {
        return ResponseEntity.ok(paymentService.getTransactionByRef(ref));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "Payment Service is running on port 8083 ✅"));
    }
}
