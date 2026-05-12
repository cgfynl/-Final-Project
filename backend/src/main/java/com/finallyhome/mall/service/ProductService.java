package com.finallyhome.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.finallyhome.mall.entity.Category;
import com.finallyhome.mall.entity.Product;
import com.finallyhome.mall.mapper.CategoryMapper;
import com.finallyhome.mall.mapper.ProductMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;

    public ProductService(ProductMapper productMapper, CategoryMapper categoryMapper) {
        this.productMapper = productMapper;
        this.categoryMapper = categoryMapper;
    }

    public List<Category> enabledCategories() {
        return categoryMapper.selectList(new QueryWrapper<Category>()
                .eq("enabled", true)
                .orderByAsc("sort_order")
                .orderByAsc("id"));
    }

    public IPage<Product> page(Long categoryId, String keyword, String sort, Integer page, Integer size) {
        int pageNo = page == null || page < 1 ? 1 : page;
        int pageSize = size == null || size < 1 ? 8 : Math.min(size, 50);
        QueryWrapper<Product> query = new QueryWrapper<Product>()
                .eq("status", "ON_SHELF");
        if (categoryId != null) {
            query.eq("category_id", categoryId);
        }
        if (keyword != null && !keyword.isBlank()) {
            query.like("name", keyword.trim());
        }
        if ("priceAsc".equals(sort)) {
            query.orderByAsc("price");
        } else if ("priceDesc".equals(sort)) {
            query.orderByDesc("price");
        } else if ("sales".equals(sort)) {
            query.orderByDesc("sales");
        } else {
            query.orderByDesc("created_at");
        }
        return productMapper.selectPage(new Page<>(pageNo, pageSize), query);
    }

    public Product detail(Long id) {
        Product product = productMapper.selectById(id);
        if (product == null || !"ON_SHELF".equals(product.status)) {
            throw new IllegalArgumentException("商品不存在或已下架");
        }
        return product;
    }
}
