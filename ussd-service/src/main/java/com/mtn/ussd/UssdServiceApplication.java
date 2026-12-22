package com.mtn.ussd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * ============================================================
 * USSD SERVICE - Entry Point
 * ============================================================
 * This is the main class that starts the USSD Service.
 *
 * This service does 3 things:
 *   1. ADMIN can manage Categories (create, update, delete)
 *   2. ADMIN can manage Products within categories
 *   3. When a user dials *140#, this service drives the menu
 *
 * The USSD menu flow looks like this:
 *
 *   User dials *140#
 *       ↓
 *   Welcome Screen:
 *       1. Airtime
 *       2. Data Bundles
 *       3. Voice Bundles
 *       0. Exit
 *       ↓ (user presses 1)
 *   Products under "Airtime":
 *       1. 500 RWF Airtime   - 500 RWF
 *       2. 1000 RWF Airtime  - 1000 RWF
 *       0. Back
 *       ↓ (user presses 1)
 *   Confirm Purchase:
 *       Buy "500 RWF Airtime" for 500 RWF?
 *       1. Confirm
 *       2. Cancel
 *
 * Runs on port 8082.
 * ============================================================
 */
@SpringBootApplication
public class UssdServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UssdServiceApplication.class, args);
        System.out.println("✅ USSD Service is running on http://localhost:8082");
    }
}
