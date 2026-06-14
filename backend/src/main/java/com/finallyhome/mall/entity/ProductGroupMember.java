package com.finallyhome.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("product_group_members")
public class ProductGroupMember {
    @TableId(type = IdType.AUTO)
    public Long id;
    public Long groupId;
    public Long userId;
    public LocalDateTime createdAt;
}
