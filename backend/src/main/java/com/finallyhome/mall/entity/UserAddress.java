package com.finallyhome.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("user_addresses")
public class UserAddress {
    @TableId(type = IdType.AUTO)
    public Long id;
    public Long userId;
    public String receiverName;
    public String receiverPhone;
    public String region;
    public String detailAddress;
    public Boolean defaultAddress;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
}
