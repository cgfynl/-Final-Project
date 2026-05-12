package com.finallyhome.mall.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class MallDtos {
    public record ProductQuery(Long categoryId, String keyword, String sort, Integer page, Integer size) {}
    public record CartRequest(Long productId, Integer quantity) {}
    public record CartLine(Long id, Long productId, String productName, String imageUrl, BigDecimal price, Integer quantity, BigDecimal subtotal) {}
    public record CartView(List<CartLine> items, BigDecimal totalAmount) {}
    public record OrderLine(Long productId, String productName, String productImage, BigDecimal price, Integer quantity, BigDecimal subtotal) {}
    public record OrderView(Long id, String orderNo, BigDecimal totalAmount, String status, LocalDateTime createdAt, LocalDateTime paidAt, List<OrderLine> items) {}
    public record CategoryRequest(String name, Integer sortOrder, Boolean enabled) {}
    public record ProductRequest(Long categoryId, String name, BigDecimal price, Integer stock, Integer sales, String imageUrl, String description, String status) {}
    public record UserStatusRequest(String status) {}
}
