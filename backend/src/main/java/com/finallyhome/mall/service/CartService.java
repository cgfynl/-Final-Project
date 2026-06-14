package com.finallyhome.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.finallyhome.mall.dto.MallDtos.CartLine;
import com.finallyhome.mall.dto.MallDtos.CartView;
import com.finallyhome.mall.entity.CartItem;
import com.finallyhome.mall.entity.Product;
import com.finallyhome.mall.mapper.CartItemMapper;
import com.finallyhome.mall.mapper.ProductMapper;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {
    private final CartItemMapper cartItemMapper;
    private final ProductMapper productMapper;

    public CartService(CartItemMapper cartItemMapper, ProductMapper productMapper) {
        this.cartItemMapper = cartItemMapper;
        this.productMapper = productMapper;
    }

    public CartView view(Long userId) {
        List<CartItem> items = cartItemMapper.selectList(new QueryWrapper<CartItem>().eq("user_id", userId).orderByDesc("updated_at"));
        List<CartLine> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem item : items) {
            Product product = productMapper.selectById(item.productId);
            if (product == null) {
                continue;
            }
            BigDecimal subtotal = product.price.multiply(BigDecimal.valueOf(item.quantity));
            total = total.add(subtotal);
            lines.add(new CartLine(item.id, product.id, product.name, product.imageUrl, product.price, item.quantity, subtotal, product.stock, product.status));
        }
        return new CartView(lines, total);
    }

    @Transactional
    public CartView add(Long userId, Long productId, Integer quantity) {
        int qty = normalizeQuantity(quantity);
        Product product = requireProduct(productId);
        if (product.stock < qty) {
            throw new IllegalArgumentException("库存不足");
        }
        CartItem existing = cartItemMapper.selectOne(new QueryWrapper<CartItem>().eq("user_id", userId).eq("product_id", productId));
        if (existing == null) {
            CartItem item = new CartItem();
            item.userId = userId;
            item.productId = productId;
            item.quantity = qty;
            cartItemMapper.insert(item);
        } else {
            int nextQuantity = existing.quantity + qty;
            if (product.stock < nextQuantity) {
                throw new IllegalArgumentException("库存不足");
            }
            existing.quantity = nextQuantity;
            cartItemMapper.updateById(existing);
        }
        return view(userId);
    }

    @Transactional
    public CartView update(Long userId, Long productId, Integer quantity) {
        int qty = normalizeQuantity(quantity);
        Product product = requireProduct(productId);
        if (product.stock < qty) {
            throw new IllegalArgumentException("库存不足");
        }
        CartItem item = cartItemMapper.selectOne(new QueryWrapper<CartItem>().eq("user_id", userId).eq("product_id", productId));
        if (item == null) {
            throw new IllegalArgumentException("购物车商品不存在");
        }
        item.quantity = qty;
        cartItemMapper.updateById(item);
        return view(userId);
    }

    public CartView remove(Long userId, Long productId) {
        cartItemMapper.delete(new QueryWrapper<CartItem>().eq("user_id", userId).eq("product_id", productId));
        return view(userId);
    }

    public void clear(Long userId) {
        cartItemMapper.delete(new QueryWrapper<CartItem>().eq("user_id", userId));
    }

    private Product requireProduct(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null || !"ON_SHELF".equals(product.status)) {
            throw new IllegalArgumentException("商品不存在或已下架");
        }
        return product;
    }

    private int normalizeQuantity(Integer quantity) {
        if (quantity == null || quantity < 1) {
            return 1;
        }
        return Math.min(quantity, 99);
    }
}
