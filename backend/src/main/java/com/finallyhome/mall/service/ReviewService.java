package com.finallyhome.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.finallyhome.mall.dto.MallDtos.ProductReviewSection;
import com.finallyhome.mall.dto.MallDtos.ReviewRequest;
import com.finallyhome.mall.dto.MallDtos.ReviewSummary;
import com.finallyhome.mall.dto.MallDtos.ReviewView;
import com.finallyhome.mall.entity.Order;
import com.finallyhome.mall.entity.OrderItem;
import com.finallyhome.mall.entity.Product;
import com.finallyhome.mall.entity.ProductReview;
import com.finallyhome.mall.entity.User;
import com.finallyhome.mall.mapper.OrderItemMapper;
import com.finallyhome.mall.mapper.OrderMapper;
import com.finallyhome.mall.mapper.ProductMapper;
import com.finallyhome.mall.mapper.ProductReviewMapper;
import com.finallyhome.mall.mapper.UserMapper;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReviewService {
    private final ProductReviewMapper reviewMapper;
    private final ProductMapper productMapper;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final UserMapper userMapper;

    public ReviewService(ProductReviewMapper reviewMapper, ProductMapper productMapper, OrderMapper orderMapper, OrderItemMapper orderItemMapper, UserMapper userMapper) {
        this.reviewMapper = reviewMapper;
        this.productMapper = productMapper;
        this.orderMapper = orderMapper;
        this.orderItemMapper = orderItemMapper;
        this.userMapper = userMapper;
    }

    public ProductReviewSection productReviews(Long productId, Long viewerUserId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        List<ProductReview> reviews = reviewMapper.selectList(new QueryWrapper<ProductReview>()
                .eq("product_id", productId)
                .orderByDesc("created_at"));
        return new ProductReviewSection(summary(productId, reviews), reviews.stream()
                .map(review -> toView(review, viewerUserId))
                .toList());
    }

    public List<ReviewView> myReviews(Long userId) {
        return reviewMapper.selectList(new QueryWrapper<ProductReview>()
                        .eq("user_id", userId)
                        .orderByDesc("created_at"))
                .stream()
                .map(review -> toView(review, userId))
                .toList();
    }

    @Transactional
    public ReviewView create(Long userId, ReviewRequest request) {
        Long productId = request.productId();
        Long orderId = request.orderId();
        int rating = normalizeRating(request.rating());
        String content = normalizeContent(request.content());

        Order order = orderMapper.selectById(orderId);
        if (order == null || !order.userId.equals(userId)) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!"COMPLETED".equals(order.status)) {
            throw new IllegalArgumentException("确认收货后才能评价");
        }
        boolean bought = orderItemMapper.selectCount(new QueryWrapper<OrderItem>()
                .eq("order_id", orderId)
                .eq("product_id", productId)) > 0;
        if (!bought) {
            throw new IllegalArgumentException("只能评价本订单购买过的商品");
        }
        Long existed = reviewMapper.selectCount(new QueryWrapper<ProductReview>()
                .eq("user_id", userId)
                .eq("order_id", orderId)
                .eq("product_id", productId));
        if (existed > 0) {
            throw new IllegalArgumentException("该订单中的商品已评价");
        }

        ProductReview review = new ProductReview();
        review.userId = userId;
        review.productId = productId;
        review.orderId = orderId;
        review.rating = rating;
        review.content = content;
        reviewMapper.insert(review);
        return toView(reviewMapper.selectById(review.id), userId);
    }

    public boolean hasReviewed(Long userId, Long orderId, Long productId) {
        return reviewMapper.selectCount(new QueryWrapper<ProductReview>()
                .eq("user_id", userId)
                .eq("order_id", orderId)
                .eq("product_id", productId)) > 0;
    }

    private ReviewSummary summary(Long productId, List<ProductReview> reviews) {
        if (reviews.isEmpty()) {
            return new ReviewSummary(productId, 0L, BigDecimal.ZERO);
        }
        BigDecimal total = reviews.stream()
                .map(review -> BigDecimal.valueOf(review.rating))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal average = total.divide(BigDecimal.valueOf(reviews.size()), 1, RoundingMode.HALF_UP);
        return new ReviewSummary(productId, (long) reviews.size(), average);
    }

    private int normalizeRating(Integer rating) {
        if (rating == null) {
            throw new IllegalArgumentException("请选择评分");
        }
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("评分必须在 1 到 5 分之间");
        }
        return rating;
    }

    private String normalizeContent(String content) {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("请填写评价内容");
        }
        String trimmed = content.trim();
        if (trimmed.length() > 500) {
            throw new IllegalArgumentException("评价内容不能超过 500 个字");
        }
        return trimmed;
    }

    private ReviewView toView(ProductReview review, Long viewerUserId) {
        User user = userMapper.selectById(review.userId);
        boolean mine = viewerUserId != null && viewerUserId.equals(review.userId);
        return new ReviewView(
                review.id,
                review.productId,
                review.orderId,
                review.rating,
                review.content,
                user == null ? "unknown" : user.username,
                user == null ? "匿名用户" : user.nickname,
                review.createdAt,
                mine);
    }
}
