package com.finallyhome.mall.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class MallDtos {
    public record ProductQuery(Long categoryId, String keyword, String sort, Integer page, Integer size) {}
    public record CartRequest(Long productId, Integer quantity) {}
    public record CartLine(Long id, Long productId, String productName, String imageUrl, BigDecimal price, Integer quantity, BigDecimal subtotal, Integer stock, String status) {}
    public record CartView(List<CartLine> items, BigDecimal totalAmount) {}
    public record OrderLine(Long productId, String productName, String productImage, BigDecimal price, Integer quantity, BigDecimal subtotal) {}
    public record OrderView(Long id, String orderNo, BigDecimal totalAmount, BigDecimal discountAmount, BigDecimal payAmount, String status, LocalDateTime createdAt, LocalDateTime paidAt, LocalDateTime shippedAt, LocalDateTime completedAt, String logisticsNo, String refundType, String refundReason, String refundRemark, String refundRejectReason, LocalDateTime refundAt, String receiverName, String receiverPhone, String receiverAddress, List<OrderLine> items) {}
    public record CategoryRequest(String name, Integer sortOrder, Boolean enabled) {}
    public record ProductRequest(Long categoryId, String name, BigDecimal price, Integer stock, Integer sales, String imageUrl, String description, String status) {}
    public record UserStatusRequest(String status) {}
    public record OrderCreateRequest(java.util.List<Long> cartItemIds, Long addressId, String receiverName, String receiverPhone, String receiverAddress, Long userCouponId) {}
    public record AddressRequest(String receiverName, String receiverPhone, String region, String detailAddress, Boolean defaultAddress) {}
    public record AddressView(Long id, String receiverName, String receiverPhone, String region, String detailAddress, Boolean defaultAddress, LocalDateTime createdAt) {}
    public record FavoriteView(Long id, Long productId, String productName, String imageUrl, BigDecimal price, Integer sales, String productStatus, LocalDateTime createdAt) {}
    public record FavoriteState(Boolean favorite) {}
    public record ReviewRequest(Long productId, Long orderId, Integer rating, String content) {}
    public record ReviewView(Long id, Long productId, Long orderId, Integer rating, String content, String username, String nickname, LocalDateTime createdAt, Boolean mine) {}
    public record ReviewSummary(Long productId, Long count, BigDecimal averageRating) {}
    public record ProductReviewSection(ReviewSummary summary, List<ReviewView> reviews) {}
    public record GroupDealView(Long id, Long productId, String productName, String leaderNickname, Integer requiredPeople, Integer joinedPeople, Integer remainingPeople, String status, LocalDateTime expireAt, Boolean joined, List<String> memberNicknames) {}
    public record CouponView(Long id, String name, BigDecimal thresholdAmount, BigDecimal discountAmount, Integer totalCount, Integer claimedCount, Boolean enabled, LocalDateTime startAt, LocalDateTime endAt, Boolean claimed) {}
    public record UserCouponView(Long id, Long couponId, String name, BigDecimal thresholdAmount, BigDecimal discountAmount, String status, Long orderId, LocalDateTime claimedAt, LocalDateTime usedAt, Boolean usable) {}
    public record BrowseHistoryView(Long id, Long productId, String productName, String imageUrl, BigDecimal price, Integer sales, String productStatus, LocalDateTime viewedAt) {}
    public record RefundRequest(String type, String reason, String remark) {}
    public record RefundAuditRequest(String rejectReason) {}
}
