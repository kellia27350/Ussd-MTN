package com.mtn.ussd.controller;

import com.mtn.ussd.dto.UssdRequest;
import com.mtn.ussd.dto.UssdResponse;
import com.mtn.ussd.service.UssdMenuService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Receives USSD key-press events from the telecom gateway
 * and returns the next screen to display on the user's phone.
 */
@RestController
@RequestMapping("/ussd")
public class UssdController {

    private final UssdMenuService ussdMenuService;

    public UssdController(UssdMenuService ussdMenuService) {
        this.ussdMenuService = ussdMenuService;
    }

    @PostMapping
    public ResponseEntity<UssdResponse> handleUssd(@RequestBody UssdRequest request) {
        return ResponseEntity.ok(ussdMenuService.handleRequest(request));
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "USSD Service running on port 8082 ✅"));
    }
}
