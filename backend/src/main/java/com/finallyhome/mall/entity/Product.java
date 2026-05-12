package com.finallyhome.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("products")
public class Product {
    @TableId(type = IdType.AUTO)
    public Long id;
    public Long categoryId;
    public String name;
    public BigDecimal price;
    public Integer stock;
    public Integer sales;
    public String imageUrl;
    public String description;
    public String status;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
}
