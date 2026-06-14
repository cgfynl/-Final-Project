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
    public ApiResponse<OrderView> create(@org.springframework.web.bind.annotation.RequestBody(required = false) com.finallyhome.mall.dto.MallDtos.OrderCreateRequest request) {
        java.util.List<Long> cartItemIds = request != null ? request.cartItemIds() : null;
        Long addressId = request != null ? request.addressId() : null;
        String receiverName = request != null ? request.receiverName() : null;
        String receiverPhone = request != null ? request.receiverPhone() : null;
        String receiverAddress = request != null ? request.receiverAddress() : null;
        Long userCouponId = request != null ? request.userCouponId() : null;
        return ApiResponse.ok(orderService.createFromCart(SecurityUtils.currentUserId(), cartItemIds, addressId, receiverName, receiverPhone, receiverAddress, userCouponId));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<OrderView> cancel(@PathVariable Long id) {
        return ApiResponse.ok(orderService.cancel(SecurityUtils.currentUserId(), id));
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

    @PostMapping("/{id}/complete")
    public ApiResponse<OrderView> complete(@PathVariable Long id) {
        return ApiResponse.ok(orderService.complete(SecurityUtils.currentUserId(), id));
    }

    @PostMapping("/{id}/refund")
    public ApiResponse<OrderView> refund(@PathVariable Long id, @org.springframework.web.bind.annotation.RequestBody(required = false) com.finallyhome.mall.dto.MallDtos.RefundRequest request) {
        String type = request == null ? null : request.type();
        String reason = request == null ? null : request.reason();
        String remark = request == null ? null : request.remark();
        return ApiResponse.ok(orderService.refund(SecurityUtils.currentUserId(), id, type, reason, remark));
    }
}
