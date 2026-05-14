package com.rk.bt3.controller;

import com.rk.bt3.entity.Order;
import com.rk.bt3.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @GetMapping("/history")
    public String history(@RequestParam Long userId, @RequestParam(required = false) String status, @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, @RequestParam(defaultValue = "createdAt") String sortBy, @RequestParam(defaultValue = "desc") String sortDir, Model model) {
        String safeSortBy = orderService.normalizeSortBy(sortBy);
        int safeSize = orderService.normalizeSize(size);

        Page<Order> orderPage = orderService.getOrderHistory(userId, status, page, safeSize, safeSortBy, sortDir);

        model.addAttribute("orders", orderPage.getContent());
        model.addAttribute("currentPage", orderPage.getNumber());
        model.addAttribute("totalPages", orderPage.getTotalPages());
        model.addAttribute("totalItems", orderPage.getTotalElements());
        model.addAttribute("userId", userId);
        model.addAttribute("status", status == null ? "" : status);
        model.addAttribute("size", safeSize);
        model.addAttribute("sortBy", safeSortBy);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("reverseSortDir", "asc".equalsIgnoreCase(sortDir) ? "desc" : "asc");

        return "order-history";
    }
}
