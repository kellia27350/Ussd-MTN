package com.mtn.ussd.controller;

import com.mtn.ussd.dto.UssdRequest;
import com.mtn.ussd.dto.UssdResponse;
import com.mtn.ussd.service.UssdMenuService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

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

    @PostMapping(value = "/text", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> handleUssdText(@RequestBody UssdRequest request) {
        UssdResponse response = ussdMenuService.handleRequest(request);
        return ResponseEntity.ok(response.getMessage());
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "USSD Service running on port 8082 ✅"));
    }
}
