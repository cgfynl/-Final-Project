package com.finallyhome.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("product_reviews")
public class ProductReview {
    @TableId(type = IdType.AUTO)
    public Long id;
    public Long userId;
    public Long productId;
    public Long orderId;
    public Integer rating;
    public String content;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
}
