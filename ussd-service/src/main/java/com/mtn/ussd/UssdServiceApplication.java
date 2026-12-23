package com.mtn.ussd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class UssdServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(UssdServiceApplication.class, args);
        System.out.println("✅ USSD Service is running on http://localhost:8082");
    }
}
