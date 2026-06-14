package com.finallyhome.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("product_groups")
public class ProductGroup {
    @TableId(type = IdType.AUTO)
    public Long id;
    public Long productId;
    public Long leaderUserId;
    public Integer requiredPeople;
    public Integer joinedPeople;
    public String status;
    public LocalDateTime expireAt;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
}
