package com.finallyhome.mall.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.finallyhome.mall.entity.Category;
import com.finallyhome.mall.entity.Product;
import com.finallyhome.mall.entity.User;
import com.finallyhome.mall.mapper.CategoryMapper;
import com.finallyhome.mall.mapper.ProductMapper;
import com.finallyhome.mall.mapper.UserMapper;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final ProductMapper productMapper;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserMapper userMapper, CategoryMapper categoryMapper, ProductMapper productMapper, PasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.categoryMapper = categoryMapper;
        this.productMapper = productMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedCatalog();
    }

    private void seedUsers() {
        if (userMapper.selectCount(new QueryWrapper<User>().eq("username", "admin")) == 0) {
            User admin = new User();
            admin.username = "admin";
            admin.password = passwordEncoder.encode("admin123");
            admin.nickname = "商城管理员";
            admin.role = "ADMIN";
            admin.status = "ACTIVE";
            userMapper.insert(admin);
        }
        if (userMapper.selectCount(new QueryWrapper<User>().eq("username", "user")) == 0) {
            User user = new User();
            user.username = "user";
            user.password = passwordEncoder.encode("user123");
            user.nickname = "演示用户";
            user.role = "USER";
            user.status = "ACTIVE";
            userMapper.insert(user);
        }
    }

    private void seedCatalog() {
        if (categoryMapper.selectCount(null) > 0) {
            fixKnownImageUrls();
            return;
        }
        Category phone = category("数码手机", 1);
        Category home = category("品质家电", 2);
        Category food = category("休闲零食", 3);
        List.of(phone, home, food).forEach(categoryMapper::insert);

        product(phone.id, "星河 Pro 手机", "高刷屏、长续航、轻薄机身，适合日常学习和娱乐。", "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=800", "3699.00", 80, 126);
        product(phone.id, "无线降噪耳机", "通勤和自习都能用的主动降噪耳机。", "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=800", "599.00", 120, 310);
        product(home.id, "智能空气炸锅", "可视化窗口，多菜单预设，宿舍和家庭都方便。", "https://images.unsplash.com/photo-1590794056226-79ef3a8147e1?w=800", "429.00", 60, 98);
        product(home.id, "迷你投影仪", "小空间也能拥有影院感，支持无线投屏。", "https://images.unsplash.com/photo-1512790182412-b19e6d62bc39?w=800", "1299.00", 35, 76);
        product(food.id, "坚果礼盒", "多口味混合装，适合作为下午茶和礼物。", "https://images.unsplash.com/photo-1599599810769-bcde5a160d32?w=800", "89.90", 200, 540);
        product(food.id, "低糖燕麦饼干", "低糖配方，独立包装，学习加餐更方便。", "https://images.unsplash.com/photo-1499636136210-6f4ee915583e?w=800", "39.90", 300, 420);
    }

    private void fixKnownImageUrls() {
        Product airFryer = productMapper.selectOne(new QueryWrapper<Product>().eq("name", "智能空气炸锅"));
        if (airFryer != null && (airFryer.imageUrl == null || airFryer.imageUrl.contains("1648111448171"))) {
            airFryer.imageUrl = "https://images.unsplash.com/photo-1590794056226-79ef3a8147e1?w=800";
            productMapper.updateById(airFryer);
        }
    }

    private Category category(String name, int sortOrder) {
        Category category = new Category();
        category.name = name;
        category.sortOrder = sortOrder;
        category.enabled = true;
        return category;
    }

    private void product(Long categoryId, String name, String description, String imageUrl, String price, int stock, int sales) {
        Product product = new Product();
        product.categoryId = categoryId;
        product.name = name;
        product.description = description;
        product.imageUrl = imageUrl;
        product.price = new BigDecimal(price);
        product.stock = stock;
        product.sales = sales;
        product.status = "ON_SHELF";
        productMapper.insert(product);
    }
}
