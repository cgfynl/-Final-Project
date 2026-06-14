package com.finallyhome.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("coupons")
public class Coupon {
    @TableId(type = IdType.AUTO)
    public Long id;
    public String name;
    public BigDecimal thresholdAmount;
    public BigDecimal discountAmount;
    public Integer totalCount;
    public Integer claimedCount;
    public Boolean enabled;
    public LocalDateTime startAt;
    public LocalDateTime endAt;
    public LocalDateTime createdAt;
}
