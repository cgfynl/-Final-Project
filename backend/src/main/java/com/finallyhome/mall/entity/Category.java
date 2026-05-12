package com.finallyhome.mall.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

@TableName("categories")
public class Category {
    @TableId(type = IdType.AUTO)
    public Long id;
    public String name;
    public Integer sortOrder;
    public Boolean enabled;
}
