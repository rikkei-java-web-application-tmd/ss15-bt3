package com.rk.bt3.service;
import com.rk.bt3.entity.Order;
import com.rk.bt3.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("createdAt", "totalAmount");

    public Page<Order> getOrderHistory(Long userId, String status, int page, int size, String sortBy, String sortDir) {
        page = normalizePage(page);
        size = normalizeSize(size);
        sortBy = normalizeSortBy(sortBy);
        Sort sort = buildSort(sortBy, sortDir);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Order> orderPage = findOrders(userId, status, pageable);

        if (orderPage.getTotalPages() > 0 && page >= orderPage.getTotalPages()) {
            pageable = PageRequest.of(orderPage.getTotalPages() - 1, size, sort);
            orderPage = findOrders(userId, status, pageable);
        }

        return orderPage;
    }

    public String normalizeSortBy(String sortBy) {
        if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            return "createdAt";
        }
        return sortBy;
    }

    public int normalizeSize(int size) {
        if (size <= 0) {
            return 10;
        }
        if (size > 100) {
            return 100;
        }
        return size;
    }

    public int normalizePage(int page) {
        return Math.max(page, 0);
    }

    private Sort buildSort(String sortBy, String sortDir) {
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDir) ? Sort.Direction.ASC : Sort.Direction.DESC;

        return Sort.by(direction, sortBy);
    }

    private Page<Order> findOrders(Long userId, String status, Pageable pageable) {
        if (status == null || status.isBlank()) {
            return orderRepository.findByUserId(userId, pageable);
        }
        return orderRepository.findByUserIdAndStatus(userId, status, pageable);
    }
}