package com.finallyhome.mall.controller;

import com.finallyhome.mall.common.ApiResponse;
import com.finallyhome.mall.dto.MallDtos.OrderView;
import com.finallyhome.mall.security.SecurityUtils;
import com.finallyhome.mall.service.OrderService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ApiResponse<OrderView> create() {
        return ApiResponse.ok(orderService.createFromCart(SecurityUtils.currentUserId()));
    }

    @GetMapping
    public ApiResponse<List<OrderView>> list() {
        return ApiResponse.ok(orderService.listForUser(SecurityUtils.currentUserId()));
    }

    @GetMapping("/{id}")
    public ApiResponse<OrderView> detail(@PathVariable Long id) {
        return ApiResponse.ok(orderService.detailForUser(SecurityUtils.currentUserId(), id));
    }

    @PostMapping("/{id}/pay")
    public ApiResponse<OrderView> pay(@PathVariable Long id) {
        return ApiResponse.ok(orderService.pay(SecurityUtils.currentUserId(), id));
    }
}
