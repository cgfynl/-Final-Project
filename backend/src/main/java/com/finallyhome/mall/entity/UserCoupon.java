package com.finallyhome.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("user_coupons")
public class UserCoupon {
    @TableId(type = IdType.AUTO)
    public Long id;
    public Long userId;
    public Long couponId;
    public String status;
    public Long orderId;
    public LocalDateTime claimedAt;
    public LocalDateTime usedAt;
}
