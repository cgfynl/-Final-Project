package com.finallyhome.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;

@TableName("order_items")
public class OrderItem {
    @TableId(type = IdType.AUTO)
    public Long id;
    public Long orderId;
    public Long productId;
    public String productName;
    public String productImage;
    public BigDecimal price;
    public Integer quantity;
    public BigDecimal subtotal;
}
