package com.example.ecommerce.config;

import com.example.ecommerce.entity.Order;
import com.example.ecommerce.entity.Role;
import com.example.ecommerce.entity.User;
import com.example.ecommerce.repository.OrderRepository;
import com.example.ecommerce.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataInitializer implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.default-sales.enabled:true}")
    private boolean createDefaultSales;

    @Value("${app.default-sales.username:sales}")
    private String salesUsername;

    @Value("${app.default-sales.password:Sales@123456}")
    private String salesPassword;

    @Value("${app.default-sales.email:sales@example.com}")
    private String salesEmail;

    public DataInitializer(
            UserRepository userRepository,
            OrderRepository orderRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        normalizeExistingUsers();
        normalizeExistingOrders();

        if (createDefaultSales && userRepository.findByUsername(salesUsername).isEmpty()) {
            User sales = new User();
            sales.setUsername(salesUsername);
            sales.setPassword(passwordEncoder.encode(salesPassword));
            sales.setEmail(salesEmail);
            sales.setRole(Role.SALES);
            sales.setEnabled(true);
            userRepository.save(sales);
            log.info("Created default sales account: {}", salesUsername);
        }
    }

    private void normalizeExistingUsers() {
        for (User user : userRepository.findAll()) {
            boolean changed = false;
            if (user.getRole() == null) {
                user.setRole(Role.CUSTOMER);
                changed = true;
            }
            if (user.getEnabled() == null) {
                user.setEnabled(true);
                changed = true;
            }
            if (changed) userRepository.save(user);
        }
    }

    private void normalizeExistingOrders() {
        for (Order order : orderRepository.findAll()) {
            if ("pending".equals(order.getStatus())) {
                order.setStatus("PENDING_PAYMENT");
                orderRepository.save(order);
            }
        }
    }
}
