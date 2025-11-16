package com.relatos.pocdaprspringoders.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class OrdersController {

    @Autowired(required = false)
    private RestTemplate daprRestTemplate;

    @GetMapping("/health")
    public String health() {
        return "Orders service is UP! ✅";
    }

    @PostMapping("/orders")
    public String createOrder(@RequestBody Map<String, Object> body) {
        String orderId = (String) body.getOrDefault("id", "no-id");
        Double amount = Double.valueOf(body.getOrDefault("amount", 0).toString());
        String description = (String) body.getOrDefault("description", "Sin descripción");

        // Si no hay Dapr, return normal
        if (daprRestTemplate == null) {
            return String.format("✅ Orden %s creada exitosamente por $%.2f - %s", orderId, amount, description);
        }

        try {
            // --- 1) Pago SINCRONO ---
            String response = daprRestTemplate.postForObject(
                    "/v1.0/invoke/payments-service/method/api/payments/charge/" + orderId,
                    body,
                    String.class
            );

            // --- 2) Evento ASINCRONO ---
            daprRestTemplate.postForObject(
                    "/v1.0/publish/messagebus/payment.completed",
                    Map.of(
                            "orderId", orderId,
                            "amount", amount,
                            "description", description,
                            "timestamp", System.currentTimeMillis()
                    ),
                    Void.class
            );

            return String.format(
                    "✅ Orden %s creada y pagada ($%.2f). Respuesta payments: %s",
                    orderId, amount, response
            );

        } catch (Exception e) {
            return String.format("⚠ Orden %s creada ($%.2f) pero falló el pago: %s",
                    orderId, amount, e.getMessage());
        }
    }
}
