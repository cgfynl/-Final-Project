package com.finallyhome.mall.config;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.finallyhome.mall.entity.Category;
import com.finallyhome.mall.entity.Coupon;
import com.finallyhome.mall.entity.Product;
import com.finallyhome.mall.entity.User;
import com.finallyhome.mall.mapper.CategoryMapper;
import com.finallyhome.mall.mapper.CouponMapper;
import com.finallyhome.mall.mapper.ProductMapper;
import com.finallyhome.mall.mapper.UserMapper;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final ProductMapper productMapper;
    private final CouponMapper couponMapper;
    private final PasswordEncoder passwordEncoder;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    public DataInitializer(UserMapper userMapper, CategoryMapper categoryMapper, ProductMapper productMapper, CouponMapper couponMapper, PasswordEncoder passwordEncoder, org.springframework.jdbc.core.JdbcTemplate jdbcTemplate) {
        this.userMapper = userMapper;
        this.categoryMapper = categoryMapper;
        this.productMapper = productMapper;
        this.couponMapper = couponMapper;
        this.passwordEncoder = passwordEncoder;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        checkAndUpgradeSchema();
        seedUsers();
        seedCatalog();
        seedCoupons();
    }

    private void checkAndUpgradeSchema() {
        try {
            jdbcTemplate.execute("ALTER TABLE orders ADD COLUMN receiver_name VARCHAR(100) NULL");
        } catch (Exception ignored) {}
        try {
            jdbcTemplate.execute("ALTER TABLE orders ADD COLUMN receiver_phone VARCHAR(50) NULL");
        } catch (Exception ignored) {}
        try {
            jdbcTemplate.execute("ALTER TABLE orders ADD COLUMN receiver_address VARCHAR(500) NULL");
        } catch (Exception ignored) {}
        try {
            jdbcTemplate.execute("ALTER TABLE orders ADD COLUMN discount_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00");
        } catch (Exception ignored) {}
        try {
            jdbcTemplate.execute("ALTER TABLE orders ADD COLUMN pay_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00");
        } catch (Exception ignored) {}
        try {
            jdbcTemplate.execute("ALTER TABLE orders ADD COLUMN shipped_at DATETIME NULL");
        } catch (Exception ignored) {}
        try {
            jdbcTemplate.execute("ALTER TABLE orders ADD COLUMN completed_at DATETIME NULL");
        } catch (Exception ignored) {}
        try {
            jdbcTemplate.execute("ALTER TABLE orders ADD COLUMN logistics_no VARCHAR(80) NULL");
        } catch (Exception ignored) {}
        try {
            jdbcTemplate.execute("ALTER TABLE orders ADD COLUMN refund_type VARCHAR(40) NULL");
        } catch (Exception ignored) {}
        try {
            jdbcTemplate.execute("ALTER TABLE orders ADD COLUMN refund_reason VARCHAR(300) NULL");
        } catch (Exception ignored) {}
        try {
            jdbcTemplate.execute("ALTER TABLE orders ADD COLUMN refund_remark VARCHAR(500) NULL");
        } catch (Exception ignored) {}
        try {
            jdbcTemplate.execute("ALTER TABLE orders ADD COLUMN refund_reject_reason VARCHAR(300) NULL");
        } catch (Exception ignored) {}
        try {
            jdbcTemplate.execute("ALTER TABLE orders ADD COLUMN refund_at DATETIME NULL");
        } catch (Exception ignored) {}
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS user_addresses (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  user_id BIGINT NOT NULL,
                  receiver_name VARCHAR(100) NOT NULL,
                  receiver_phone VARCHAR(50) NOT NULL,
                  region VARCHAR(120) NOT NULL,
                  detail_address VARCHAR(300) NOT NULL,
                  default_address TINYINT(1) NOT NULL DEFAULT 0,
                  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                  INDEX idx_user_addresses_user (user_id)
                )
                """);
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS product_favorites (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  user_id BIGINT NOT NULL,
                  product_id BIGINT NOT NULL,
                  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  UNIQUE KEY uk_favorite_user_product (user_id, product_id),
                  INDEX idx_product_favorites_user (user_id),
                  INDEX idx_product_favorites_product (product_id)
                )
                """);
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS product_reviews (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  user_id BIGINT NOT NULL,
                  product_id BIGINT NOT NULL,
                  order_id BIGINT NOT NULL,
                  rating INT NOT NULL,
                  content VARCHAR(500) NOT NULL,
                  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                  UNIQUE KEY uk_review_user_order_product (user_id, order_id, product_id),
                  INDEX idx_product_reviews_product (product_id),
                  INDEX idx_product_reviews_user (user_id)
                )
                """);
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS product_groups (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  product_id BIGINT NOT NULL,
                  leader_user_id BIGINT NOT NULL,
                  required_people INT NOT NULL DEFAULT 2,
                  joined_people INT NOT NULL DEFAULT 1,
                  status VARCHAR(20) NOT NULL,
                  expire_at DATETIME NOT NULL,
                  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                  INDEX idx_product_groups_product (product_id),
                  INDEX idx_product_groups_status (status)
                )
                """);
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS product_group_members (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  group_id BIGINT NOT NULL,
                  user_id BIGINT NOT NULL,
                  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  UNIQUE KEY uk_group_member (group_id, user_id),
                  INDEX idx_group_members_group (group_id),
                  INDEX idx_group_members_user (user_id)
                )
                """);
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS coupons (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  name VARCHAR(120) NOT NULL,
                  threshold_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
                  discount_amount DECIMAL(10,2) NOT NULL,
                  total_count INT NOT NULL DEFAULT 0,
                  claimed_count INT NOT NULL DEFAULT 0,
                  enabled TINYINT(1) NOT NULL DEFAULT 1,
                  start_at DATETIME NULL,
                  end_at DATETIME NULL,
                  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
                )
                """);
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS user_coupons (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  user_id BIGINT NOT NULL,
                  coupon_id BIGINT NOT NULL,
                  status VARCHAR(20) NOT NULL,
                  order_id BIGINT NULL,
                  claimed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  used_at DATETIME NULL,
                  UNIQUE KEY uk_user_coupon (user_id, coupon_id),
                  INDEX idx_user_coupons_user (user_id),
                  INDEX idx_user_coupons_coupon (coupon_id)
                )
                """);
        jdbcTemplate.execute("""
                CREATE TABLE IF NOT EXISTS browse_histories (
                  id BIGINT PRIMARY KEY AUTO_INCREMENT,
                  user_id BIGINT NOT NULL,
                  product_id BIGINT NOT NULL,
                  viewed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                  UNIQUE KEY uk_browse_user_product (user_id, product_id),
                  INDEX idx_browse_user (user_id)
                )
                """);
        jdbcTemplate.execute("UPDATE orders SET pay_amount = total_amount - discount_amount WHERE pay_amount = 0");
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
        Category phone = ensureCategory("数码手机", 1);
        Category home = ensureCategory("品质家电", 2);
        Category food = ensureCategory("休闲零食", 3);

        productIfMissing(phone.id, "星河 Pro 手机", "高刷屏、长续航、轻薄机身，适合日常学习和娱乐。", "https://images.unsplash.com/photo-1511707171634-5f897ff02aa9?w=800", "3699.00", 80, 126);
        productIfMissing(phone.id, "无线降噪耳机", "通勤和自习都能用的主动降噪耳机。", "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=800", "599.00", 120, 310);
        productIfMissing(home.id, "智能空气炸锅", "可视化窗口，多菜单预设，宿舍和家庭都方便。", "https://images.unsplash.com/photo-1590794056226-79ef3a8147e1?w=800", "429.00", 60, 98);
        productIfMissing(home.id, "迷你投影仪", "小空间也能拥有影院感，支持无线投屏。", "https://images.unsplash.com/photo-1512790182412-b19e6d62bc39?w=800", "1299.00", 35, 76);
        productIfMissing(food.id, "坚果礼盒", "多口味混合装，适合作为下午茶和礼物。", "https://images.unsplash.com/photo-1599599810769-bcde5a160d32?w=800", "89.90", 200, 540);
        productIfMissing(food.id, "低糖燕麦饼干", "低糖配方，独立包装，学习加餐更方便。", "https://images.unsplash.com/photo-1499636136210-6f4ee915583e?w=800", "39.90", 300, 420);

        productIfMissing(phone.id, "旗舰平板电脑", "高清大屏和轻薄机身，适合网课、笔记和追剧。", "https://images.unsplash.com/photo-1544244015-0df4b3ffc6b0?w=800", "2499.00", 70, 158);
        productIfMissing(phone.id, "便携蓝牙音箱", "小体积大音量，支持户外和宿舍聚会使用。", "https://images.unsplash.com/photo-1608043152269-423dbba4e7e1?w=800", "199.00", 150, 286);
        productIfMissing(phone.id, "智能运动手表", "记录心率、步数和睡眠数据，日常运动更直观。", "https://images.unsplash.com/photo-1523275335684-37898b6baf30?w=800", "699.00", 90, 214);
        productIfMissing(phone.id, "65W 氮化镓充电器", "多口快充，小巧便携，手机电脑都能充。", "https://images.unsplash.com/photo-1583863788434-e58a36330cf0?w=800", "129.00", 180, 360);
        productIfMissing(phone.id, "机械键盘套装", "清脆手感搭配无线连接，学习和办公都顺手。", "https://images.unsplash.com/photo-1587829741301-dc798b83add3?w=800", "359.00", 85, 176);

        productIfMissing(home.id, "恒温电热水壶", "多档温控和自动保温，泡茶冲奶都方便。", "https://images.unsplash.com/photo-1610632380989-680fe40816c6?w=800", "169.00", 110, 240);
        productIfMissing(home.id, "轻音扫地机器人", "自动规划路线，低噪清扫，适合日常地面维护。", "https://images.unsplash.com/photo-1603618090561-412154b4bd1b?w=800", "1699.00", 45, 82);
        productIfMissing(home.id, "护眼智能台灯", "无频闪照明，三档色温，夜间学习更舒适。", "https://images.unsplash.com/photo-1507473885765-e6ed057f782c?w=800", "239.00", 130, 310);
        productIfMissing(home.id, "多功能料理机", "搅拌、榨汁和研磨一机完成，早餐准备更省心。", "https://images.unsplash.com/photo-1570222094114-d054a817e56b?w=800", "499.00", 65, 135);
        productIfMissing(home.id, "便携挂烫机", "快速出蒸汽，衣物护理更轻松，出差也能带。", "https://images.unsplash.com/photo-1524758631624-e2822e304c36?w=800", "189.00", 95, 168);

        productIfMissing(food.id, "手冲咖啡豆", "中度烘焙，坚果和焦糖香气明显，适合日常手冲。", "https://images.unsplash.com/photo-1447933601403-0c6688de566e?w=800", "68.00", 160, 420);
        productIfMissing(food.id, "海苔脆片组合", "酥脆薄片，多种口味混合，追剧解馋刚刚好。", "https://images.unsplash.com/photo-1566478989037-eec170784d0b?w=800", "29.90", 260, 510);
        productIfMissing(food.id, "果干酸奶麦片", "果干、谷物和酸奶块组合，早餐或加餐都合适。", "https://images.unsplash.com/photo-1517093157656-b9eccef91cb1?w=800", "49.90", 220, 390);
        productIfMissing(food.id, "巧克力曲奇礼盒", "浓郁可可香，独立包装，分享和送礼都体面。", "https://images.unsplash.com/photo-1486427944299-d1955d23e34d?w=800", "59.90", 180, 330);
        productIfMissing(food.id, "无糖气泡水整箱", "零糖清爽口感，多口味组合，适合囤在宿舍。", "https://images.unsplash.com/photo-1600271886742-f049cd451bba?w=800", "79.90", 140, 280);

        fixKnownImageUrls();
    }

    private void fixKnownImageUrls() {
        Product airFryer = productMapper.selectOne(new QueryWrapper<Product>().eq("name", "智能空气炸锅"));
        if (airFryer != null && (airFryer.imageUrl == null || airFryer.imageUrl.contains("1648111448171"))) {
            airFryer.imageUrl = "https://images.unsplash.com/photo-1590794056226-79ef3a8147e1?w=800";
            productMapper.updateById(airFryer);
        }
    }

    private void seedCoupons() {
        if (couponMapper.selectCount(null) > 0) {
            return;
        }
        coupon("新人无门槛 5 元券", "0.00", "5.00", 300);
        coupon("满 99 减 15 补贴券", "99.00", "15.00", 200);
        coupon("满 399 减 60 大额券", "399.00", "60.00", 120);
        coupon("满 999 减 180 数码券", "999.00", "180.00", 80);
    }

    private void coupon(String name, String threshold, String discount, int totalCount) {
        Coupon coupon = new Coupon();
        coupon.name = name;
        coupon.thresholdAmount = new BigDecimal(threshold);
        coupon.discountAmount = new BigDecimal(discount);
        coupon.totalCount = totalCount;
        coupon.claimedCount = 0;
        coupon.enabled = true;
        couponMapper.insert(coupon);
    }

    private Category category(String name, int sortOrder) {
        Category category = new Category();
        category.name = name;
        category.sortOrder = sortOrder;
        category.enabled = true;
        return category;
    }

    private Category ensureCategory(String name, int sortOrder) {
        Category category = categoryMapper.selectOne(new QueryWrapper<Category>().eq("name", name));
        if (category != null) {
            return category;
        }
        category = category(name, sortOrder);
        categoryMapper.insert(category);
        return category;
    }

    private void productIfMissing(Long categoryId, String name, String description, String imageUrl, String price, int stock, int sales) {
        if (productMapper.selectCount(new QueryWrapper<Product>().eq("name", name)) > 0) {
            return;
        }
        product(categoryId, name, description, imageUrl, price, stock, sales);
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
