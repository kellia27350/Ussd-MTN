package com.mtn.payment.repository;

import com.mtn.payment.model.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByTransactionRef(String transactionRef);

    List<Transaction> findByPhoneNumberOrderByCreatedAtDesc(String phoneNumber);

    List<Transaction> findByPhoneNumberAndStatusOrderByCreatedAtDesc(
            String phoneNumber,
            Transaction.TransactionStatus status);
}
