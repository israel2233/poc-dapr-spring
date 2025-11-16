package com.relatos.pocdaprspringpayments.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// payments-service/src/main/java/.../PaymentsController.java
@RestController
@RequestMapping("/api/payments")
public class PaymentsController {

    @PostMapping("/charge/{id}")
    public ResponseEntity<String> charge(@PathVariable String id, @RequestBody(required = false) Map<String, Object> body) {
        System.out.println("✅ Cobro recibido para orden " + id + " con payload " + body);
        return ResponseEntity.ok("Payment processed for order " + id);
    }
}