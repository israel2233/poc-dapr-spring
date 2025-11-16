package com.relatos.notificationservice.controller;

import io.dapr.Topic;
import io.dapr.client.domain.CloudEvent;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class NotificationSubscriber {

    @Topic(name = "payment.completed", pubsubName = "messagebus")
    @PostMapping(path = "/payments/completed")
    public ResponseEntity<String> onPaymentCompleted(@RequestBody(required = false) CloudEvent<Map<String, Object>> cloudEvent) {

        Map<String, Object> data = cloudEvent.getData();

        System.out.println("📩 Notificación recibida!");
        System.out.println("Order ID: " + data.get("orderId"));
        System.out.println("Amount: " + data.get("amount"));
        System.out.println("Description: " + data.get("description"));

        return ResponseEntity.ok("received");
    }
}