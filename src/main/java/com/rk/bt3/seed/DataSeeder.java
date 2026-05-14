package com.rk.bt3.seed;

import com.rk.bt3.entity.Order;
import com.rk.bt3.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final OrderRepository orderRepository;

    @Override
    public void run(String... args) {
        List<Order> orders = List.of(
                createOrder(1L, "PROCESSING", 1200000.0, 1),
                createOrder(1L, "SHIPPED", 2500000.0, 2),
                createOrder(1L, "CANCELLED", 800000.0, 3),
                createOrder(1L, "DELIVERED", 3200000.0, 4),
                createOrder(1L, "PROCESSING", 1500000.0, 5),
                createOrder(1L, "SHIPPED", 4100000.0, 6),
                createOrder(1L, "DELIVERED", 990000.0, 7),
                createOrder(1L, "CANCELLED", 650000.0, 8),
                createOrder(1L, "PROCESSING", 2700000.0, 9),
                createOrder(1L, "SHIPPED", 3500000.0, 10),
                createOrder(1L, "DELIVERED", 4500000.0, 11),
                createOrder(1L, "PROCESSING", 1800000.0, 12),
                createOrder(2L, "PROCESSING", 500000.0, 1),
                createOrder(2L, "DELIVERED", 900000.0, 2)
        );

        orderRepository.saveAll(orders);
    }

    private Order createOrder(Long userId, String status, Double totalAmount, int daysAgo) {
        return Order.builder().userId(userId).status(status).totalAmount(totalAmount).createdAt(LocalDateTime.now().minusDays(daysAgo)).build();
    }
}
