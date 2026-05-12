package com.finallyhome.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("cart_items")
public class CartItem {
    @TableId(type = IdType.AUTO)
    public Long id;
    public Long userId;
    public Long productId;
    public Integer quantity;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
}
