package com.finallyhome.mall.controller;

import com.finallyhome.mall.common.ApiResponse;
import com.finallyhome.mall.dto.MallDtos.CartRequest;
import com.finallyhome.mall.dto.MallDtos.CartView;
import com.finallyhome.mall.security.SecurityUtils;
import com.finallyhome.mall.service.CartService;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    @GetMapping
    public ApiResponse<CartView> view() {
        return ApiResponse.ok(cartService.view(SecurityUtils.currentUserId()));
    }

    @PostMapping
    public ApiResponse<CartView> add(@RequestBody CartRequest request) {
        return ApiResponse.ok(cartService.add(SecurityUtils.currentUserId(), request.productId(), request.quantity()));
    }

    @PutMapping
    public ApiResponse<CartView> update(@RequestBody CartRequest request) {
        return ApiResponse.ok(cartService.update(SecurityUtils.currentUserId(), request.productId(), request.quantity()));
    }

    @DeleteMapping
    public ApiResponse<CartView> remove(@RequestParam Long productId) {
        return ApiResponse.ok(cartService.remove(SecurityUtils.currentUserId(), productId));
    }

    @DeleteMapping("/clear")
    public ApiResponse<Void> clear() {
        cartService.clear(SecurityUtils.currentUserId());
        return ApiResponse.ok(null);
    }
}
