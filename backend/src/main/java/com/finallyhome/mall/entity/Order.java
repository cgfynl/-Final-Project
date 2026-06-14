package com.finallyhome.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("orders")
public class Order {
    @TableId(type = IdType.AUTO)
    public Long id;
    public String orderNo;
    public Long userId;
    public BigDecimal totalAmount;
    public BigDecimal discountAmount;
    public BigDecimal payAmount;
    public String status;
    public LocalDateTime createdAt;
    public LocalDateTime paidAt;
    public LocalDateTime shippedAt;
    public LocalDateTime completedAt;
    public String logisticsNo;
    public String refundType;
    public String refundReason;
    public String refundRemark;
    public String refundRejectReason;
    public LocalDateTime refundAt;
    public String receiverName;
    public String receiverPhone;
    public String receiverAddress;
}
