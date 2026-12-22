package com.mtn.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ============================================================
 * PAYMENT SERVICE - Entry Point
 * ============================================================
 * This service handles all financial transactions for MTN *140#.
 *
 * When a user confirms a purchase in the USSD menu:
 *   1. ussd-service calls POST /payments/process
 *   2. payment-service validates the request
 *   3. Records the transaction in payment_db
 *   4. Returns SUCCESS or FAILED
 *
 * Every transaction is permanently stored for:
 *   - Auditing (who paid what and when)
 *   - Customer support (resolve disputes)
 *   - Reporting (revenue, popular products)
 *
 * Runs on port 8083.
 * ============================================================
 */
@SpringBootApplication
public class PaymentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
        System.out.println("✅ Payment Service is running on http://localhost:8083");
    }
}
