package com.finallyhome.mall.controller;

import com.finallyhome.mall.common.ApiResponse;
import com.finallyhome.mall.dto.MallDtos.ProductReviewSection;
import com.finallyhome.mall.dto.MallDtos.ReviewRequest;
import com.finallyhome.mall.dto.MallDtos.ReviewView;
import com.finallyhome.mall.security.SecurityUtils;
import com.finallyhome.mall.service.ReviewService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {
    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @GetMapping("/products/{productId}")
    public ApiResponse<ProductReviewSection> productReviews(@PathVariable Long productId) {
        return ApiResponse.ok(reviewService.productReviews(productId, SecurityUtils.currentUserIdOrNull()));
    }

    @GetMapping("/mine")
    public ApiResponse<List<ReviewView>> myReviews() {
        return ApiResponse.ok(reviewService.myReviews(SecurityUtils.currentUserId()));
    }

    @GetMapping("/check")
    public ApiResponse<Boolean> hasReviewed(@RequestParam Long orderId, @RequestParam Long productId) {
        return ApiResponse.ok(reviewService.hasReviewed(SecurityUtils.currentUserId(), orderId, productId));
    }

    @PostMapping
    public ApiResponse<ReviewView> create(@RequestBody ReviewRequest request) {
        return ApiResponse.ok(reviewService.create(SecurityUtils.currentUserId(), request));
    }
}
