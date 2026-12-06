package com.ecommerce.service;

import com.ecommerce.event.OrderCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailNotificationService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromEmail;

    public void sendOrderConfirmation(OrderCreatedEvent event) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(fromEmail);

        message.setTo(event.userEmail());

        message.setSubject(
                "Your order #" + event.orderId() + " has been placed!");

        message.setText("""
                Hello,

                Thank you for shopping with us!

                Your order has been successfully placed.

                Order Details:
                -------------------------
                Order ID: %s
                Total Amount: %s
                Order Status: %s
                -------------------------

                Thank you for shopping with us!

                Regards,
                E-Commerce Team
                """.formatted(
                event.orderId(),
                event.totalAmount(),
                event.status()
        ));

        // Send email
        mailSender.send(message);

        log.info(
                "Order confirmation email sent for order ID: {}",
                event.orderId()
        );
    }
}