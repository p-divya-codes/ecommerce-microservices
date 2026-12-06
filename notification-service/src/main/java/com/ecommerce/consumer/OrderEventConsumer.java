package com.ecommerce.consumer;

import com.ecommerce.event.OrderCreatedEvent;
import com.ecommerce.service.EmailNotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderEventConsumer {

    private final EmailNotificationService emailNotificationService;

    @KafkaListener(topics = "order-created")
    public void consumeOrderCreatedEvent(OrderCreatedEvent event) {

        log.info("Received new order event from Kafka");
        log.info("Order ID: {}", event.orderId());

        emailNotificationService.sendOrderConfirmation(event);

        log.info(
                "Order notification processed for order ID: {}",
                event.orderId()
        );
    }
}