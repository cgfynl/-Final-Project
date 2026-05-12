package com.finallyhome.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.finallyhome.mall.dto.MallDtos.CategoryRequest;
import com.finallyhome.mall.dto.MallDtos.ProductRequest;
import com.finallyhome.mall.dto.MallDtos.UserStatusRequest;
import com.finallyhome.mall.entity.Category;
import com.finallyhome.mall.entity.Product;
import com.finallyhome.mall.entity.User;
import com.finallyhome.mall.mapper.CategoryMapper;
import com.finallyhome.mall.mapper.ProductMapper;
import com.finallyhome.mall.mapper.UserMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AdminService {
    private final CategoryMapper categoryMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;

    public AdminService(CategoryMapper categoryMapper, ProductMapper productMapper, UserMapper userMapper) {
        this.categoryMapper = categoryMapper;
        this.productMapper = productMapper;
        this.userMapper = userMapper;
    }

    public List<Category> categories() {
        return categoryMapper.selectList(new QueryWrapper<Category>().orderByAsc("sort_order").orderByAsc("id"));
    }

    public Category saveCategory(Long id, CategoryRequest request) {
        Category category = id == null ? new Category() : categoryMapper.selectById(id);
        if (category == null) {
            throw new IllegalArgumentException("分类不存在");
        }
        category.name = request.name();
        category.sortOrder = request.sortOrder() == null ? 0 : request.sortOrder();
        category.enabled = request.enabled() == null || request.enabled();
        if (id == null) {
            categoryMapper.insert(category);
        } else {
            categoryMapper.updateById(category);
        }
        return category;
    }

    public void deleteCategory(Long id) {
        categoryMapper.deleteById(id);
    }

    public List<Product> products() {
        return productMapper.selectList(new QueryWrapper<Product>().orderByDesc("updated_at"));
    }

    public Product saveProduct(Long id, ProductRequest request) {
        Product product = id == null ? new Product() : productMapper.selectById(id);
        if (product == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        product.categoryId = request.categoryId();
        product.name = request.name();
        product.price = request.price();
        product.stock = request.stock() == null ? 0 : request.stock();
        product.sales = request.sales() == null ? 0 : request.sales();
        product.imageUrl = request.imageUrl();
        product.description = request.description();
        product.status = request.status() == null ? "ON_SHELF" : request.status();
        if (id == null) {
            productMapper.insert(product);
        } else {
            productMapper.updateById(product);
        }
        return product;
    }

    public Product updateProductStatus(Long id, String status) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        product.status = status;
        productMapper.updateById(product);
        return product;
    }

    public List<User> users() {
        return userMapper.selectList(new QueryWrapper<User>().orderByDesc("created_at"));
    }

    public User updateUserStatus(Long id, UserStatusRequest request) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if ("ADMIN".equals(user.role)) {
            throw new IllegalArgumentException("管理员账号不能禁用");
        }
        user.status = request.status();
        userMapper.updateById(user);
        return user;
    }
}
