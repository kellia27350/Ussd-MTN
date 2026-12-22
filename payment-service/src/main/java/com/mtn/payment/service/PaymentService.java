package com.mtn.payment.service;

import com.mtn.payment.dto.PaymentRequest;
import com.mtn.payment.dto.PaymentResponse;
import com.mtn.payment.model.Transaction;
import com.mtn.payment.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * ============================================================
 * PAYMENT SERVICE (Business Logic)
 * ============================================================
 * This class handles the actual processing of payments.
 *
 * In a real production system, this service would:
 *   - Connect to MTN's Mobile Money API
 *   - Deduct the amount from the customer's MoMo wallet
 *   - Confirm the transaction
 *
 * For now, we simulate the payment logic so you can test
 * the full flow end-to-end. The structure is production-ready —
 * you just swap the simulation block for a real MoMo API call.
 *
 * Every payment attempt is saved to the database regardless
 * of whether it succeeds or fails.
 * ============================================================
 */
@Service
public class PaymentService {

    private final TransactionRepository transactionRepository;

    /**
     * Constructor injection — Spring provides the TransactionRepository bean automatically.
     * This replaces the Lombok @RequiredArgsConstructor annotation.
     */
    public PaymentService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    @Value("${payment.max-transaction-amount}")
    private BigDecimal maxAmount;

    @Value("${payment.min-transaction-amount}")
    private BigDecimal minAmount;

    // Counter used to generate unique transaction reference numbers
    // In production, use a UUID or database sequence instead
    private static final AtomicLong txnCounter = new AtomicLong(0);

    /**
     * PROCESS a payment.
     *
     * Flow:
     * 1. Validate the amount is within limits
     * 2. Generate a unique transaction reference
     * 3. Create a PENDING transaction record in the database
     * 4. Simulate/execute the actual payment
     * 5. Update the transaction as SUCCESS or FAILED
     * 6. Return the result to ussd-service
     *
     * @param request the payment details from ussd-service
     * @return PaymentResponse with status SUCCESS or FAILED
     */
    public PaymentResponse processPayment(PaymentRequest request) {

        // Step 1: Validate the amount
        if (request.getAmount().compareTo(minAmount) < 0) {
            return buildFailedResponse(null, request,
                "Amount too small. Minimum is " + minAmount + " RWF.");
        }
        if (request.getAmount().compareTo(maxAmount) > 0) {
            return buildFailedResponse(null, request,
                "Amount too large. Maximum is " + maxAmount + " RWF.");
        }

        // Step 2: Generate a unique reference number
        String ref = generateTransactionRef();

        // Step 3: Save a PENDING transaction record first
        // This ensures we have a record even if something crashes during payment
        Transaction transaction = new Transaction();
        transaction.setTransactionRef(ref);
        transaction.setPhoneNumber(request.getPhoneNumber());
        transaction.setProductId(request.getProductId());
        transaction.setProductName(request.getProductName() != null ? request.getProductName() : "Unknown Product");
        transaction.setAmount(request.getAmount());
        transaction.setDescription(request.getDescription());
        transaction.setStatus(Transaction.TransactionStatus.PENDING);
        transactionRepository.save(transaction);

        // Step 4: Execute the payment
        // ─────────────────────────────────────────────────────────────
        // TODO: Replace this block with a real MTN MoMo API call.
        // For now, we simulate success for all valid transactions.
        // ─────────────────────────────────────────────────────────────
        boolean paymentSucceeded = simulatePayment(request.getPhoneNumber(), request.getAmount());

        // Step 5: Update the transaction with the final result
        transaction.setCompletedAt(LocalDateTime.now());

        if (paymentSucceeded) {
            transaction.setStatus(Transaction.TransactionStatus.SUCCESS);
            transactionRepository.save(transaction);

            return new PaymentResponse(
                "SUCCESS",
                ref,
                request.getPhoneNumber(),
                request.getAmount(),
                "Payment of " + request.getAmount() + " RWF successful!",
                LocalDateTime.now()
            );

        } else {
            transaction.setStatus(Transaction.TransactionStatus.FAILED);
            transaction.setFailureReason("Insufficient balance or payment declined");
            transactionRepository.save(transaction);

            return new PaymentResponse(
                "FAILED",
                ref,
                request.getPhoneNumber(),
                request.getAmount(),
                "Payment failed. Please check your balance.",
                LocalDateTime.now()
            );
        }
    }

    /**
     * Get all transactions for a phone number (payment history).
     */
    public List<Transaction> getTransactionHistory(String phoneNumber) {
        return transactionRepository
            .findByPhoneNumberOrderByCreatedAtDesc(phoneNumber);
    }

    /**
     * Get a specific transaction by its reference number.
     */
    public Transaction getTransactionByRef(String ref) {
        return transactionRepository.findByTransactionRef(ref)
            .orElseThrow(() -> new RuntimeException(
                "Transaction not found with reference: " + ref
            ));
    }

    // ================================================================
    // PRIVATE HELPERS
    // ================================================================

    /**
     * Generate a unique transaction reference number.
     * Format: TXN-YYYYMMDD-XXXXXX  (e.g. TXN-20241118-000001)
     */
    private String generateTransactionRef() {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count  = txnCounter.incrementAndGet();
        return String.format("TXN-%s-%06d", date, count);
    }

    /**
     * SIMULATED payment processing.
     *
     * In production, this is where you call:
     *   - MTN Mobile Money API
     *   - Or any other payment gateway
     *
     * For now: all amounts ≤ 50,000 RWF succeed, above that fails.
     * This lets you test both success and failure paths.
     */
    private boolean simulatePayment(String phoneNumber, BigDecimal amount) {
        // Simulate: amounts above 50,000 RWF are "declined"
        return amount.compareTo(new BigDecimal("50000")) <= 0;
    }

    /**
     * Build a failed payment response without saving a full transaction.
     * Used for validation failures (before we even try to process).
     */
    private PaymentResponse buildFailedResponse(
            String ref, PaymentRequest request, String reason) {

        // Save the failed attempt to the database for audit purposes
        if (ref == null) ref = generateTransactionRef();

        Transaction failed = new Transaction();
        failed.setTransactionRef(ref);
        failed.setPhoneNumber(request.getPhoneNumber());
        failed.setProductId(request.getProductId() != null ? request.getProductId() : 0L);
        failed.setProductName("Unknown");
        failed.setAmount(request.getAmount() != null ? request.getAmount() : BigDecimal.ZERO);
        failed.setStatus(Transaction.TransactionStatus.FAILED);
        failed.setFailureReason(reason);
        failed.setCompletedAt(LocalDateTime.now());
        transactionRepository.save(failed);

        return new PaymentResponse(
            "FAILED",
            ref,
            request.getPhoneNumber(),
            request.getAmount(),
            reason,
            LocalDateTime.now()
        );
    }
}
