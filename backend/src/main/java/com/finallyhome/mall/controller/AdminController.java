package com.finallyhome.mall.controller;

import com.finallyhome.mall.common.ApiResponse;
import com.finallyhome.mall.dto.AuthDtos.UserView;
import com.finallyhome.mall.dto.MallDtos.CategoryRequest;
import com.finallyhome.mall.dto.MallDtos.OrderView;
import com.finallyhome.mall.dto.MallDtos.ProductRequest;
import com.finallyhome.mall.dto.MallDtos.UserStatusRequest;
import com.finallyhome.mall.entity.Category;
import com.finallyhome.mall.entity.Product;
import com.finallyhome.mall.entity.User;
import com.finallyhome.mall.service.AdminService;
import com.finallyhome.mall.service.AuthService;
import com.finallyhome.mall.service.OrderService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService adminService;
    private final OrderService orderService;
    private final AuthService authService;

    public AdminController(AdminService adminService, OrderService orderService, AuthService authService) {
        this.adminService = adminService;
        this.orderService = orderService;
        this.authService = authService;
    }

    @GetMapping("/categories")
    public ApiResponse<List<Category>> categories() {
        return ApiResponse.ok(adminService.categories());
    }

    @PostMapping("/categories")
    public ApiResponse<Category> createCategory(@RequestBody CategoryRequest request) {
        return ApiResponse.ok(adminService.saveCategory(null, request));
    }

    @PutMapping("/categories/{id}")
    public ApiResponse<Category> updateCategory(@PathVariable Long id, @RequestBody CategoryRequest request) {
        return ApiResponse.ok(adminService.saveCategory(id, request));
    }

    @DeleteMapping("/categories/{id}")
    public ApiResponse<Void> deleteCategory(@PathVariable Long id) {
        adminService.deleteCategory(id);
        return ApiResponse.ok(null);
    }

    @GetMapping("/products")
    public ApiResponse<List<Product>> products() {
        return ApiResponse.ok(adminService.products());
    }

    @PostMapping("/products")
    public ApiResponse<Product> createProduct(@RequestBody ProductRequest request) {
        return ApiResponse.ok(adminService.saveProduct(null, request));
    }

    @PutMapping("/products/{id}")
    public ApiResponse<Product> updateProduct(@PathVariable Long id, @RequestBody ProductRequest request) {
        return ApiResponse.ok(adminService.saveProduct(id, request));
    }

    @PutMapping("/products/{id}/status")
    public ApiResponse<Product> updateProductStatus(@PathVariable Long id, @RequestBody Map<String, String> request) {
        return ApiResponse.ok(adminService.updateProductStatus(id, request.getOrDefault("status", "OFF_SHELF")));
    }

    @GetMapping("/users")
    public ApiResponse<List<UserView>> users() {
        return ApiResponse.ok(adminService.users().stream().map(authService::toView).toList());
    }

    @PutMapping("/users/{id}/status")
    public ApiResponse<UserView> updateUserStatus(@PathVariable Long id, @RequestBody UserStatusRequest request) {
        return ApiResponse.ok(authService.toView(adminService.updateUserStatus(id, request)));
    }

    @GetMapping("/orders")
    public ApiResponse<List<OrderView>> orders() {
        return ApiResponse.ok(orderService.listAll());
    }

    @PostMapping("/orders/{id}/ship")
    public ApiResponse<OrderView> shipOrder(@PathVariable Long id) {
        return ApiResponse.ok(orderService.ship(id));
    }

    @PostMapping("/orders/{id}/refund/approve")
    public ApiResponse<OrderView> approveRefund(@PathVariable Long id) {
        return ApiResponse.ok(orderService.approveRefund(id));
    }

    @PostMapping("/orders/{id}/refund/reject")
    public ApiResponse<OrderView> rejectRefund(@PathVariable Long id, @RequestBody(required = false) com.finallyhome.mall.dto.MallDtos.RefundAuditRequest request) {
        String reason = request == null ? null : request.rejectReason();
        return ApiResponse.ok(orderService.rejectRefund(id, reason));
    }
}
