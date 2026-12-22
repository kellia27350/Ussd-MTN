package com.mtn.payment.repository;

import com.mtn.payment.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * ============================================================
 * TRANSACTION REPOSITORY
 * ============================================================
 * Database gateway for the transactions table.
 * ============================================================
 */
@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    /**
     * Find a transaction by its reference number.
     * Used when checking the status of a specific payment.
     */
    Optional<Transaction> findByTransactionRef(String transactionRef);

    /**
     * Get all transactions for a specific phone number.
     * Returns them newest-first.
     * Used when a customer wants to see their payment history.
     */
    List<Transaction> findByPhoneNumberOrderByCreatedAtDesc(String phoneNumber);

    /**
     * Get all SUCCESSFUL transactions for a phone number.
     * Useful for showing "Your purchase history".
     */
    List<Transaction> findByPhoneNumberAndStatusOrderByCreatedAtDesc(
        String phoneNumber,
        Transaction.TransactionStatus status
    );
}
