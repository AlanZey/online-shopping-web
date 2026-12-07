package com.example.ecommerce.repository.service;

import com.example.ecommerce.entity.Order;
import com.example.ecommerce.entity.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    private static final Logger log = LoggerFactory.getLogger(EmailService.class);

    private final JavaMailSender mailSender;

    @Value("${app.email.enabled:false}")
    private boolean emailEnabled;

    @Value("${spring.mail.username:no-reply@online-shopping.local}")
    private String fromAddress;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public boolean sendOrderConfirmation(User user, Order order) {
        String recipient = user.getEmail();
        if (recipient == null || recipient.isBlank()) {
            log.warn("Order {} paid, but user {} has no email address", order.getId(), user.getUsername());
            return false;
        }

        String subject = "订单确认 - 在线商城 #" + order.getId();
        String body = "您好 " + user.getUsername() + "：\n\n"
                + "您的订单已付款成功。\n"
                + "订单号：" + order.getId() + "\n"
                + "订单金额：" + order.getTotalPrice() + " 元\n"
                + "下单时间：" + order.getCreatedAt() + "\n\n"
                + "感谢您的购买。";

        if (!emailEnabled) {
            log.info("Email is disabled. Simulated confirmation for {}:\n{}", recipient, body);
            return false;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(recipient);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            return true;
        } catch (Exception e) {
            log.error("Failed to send order confirmation to {}", recipient, e);
            return false;
        }
    }
}
