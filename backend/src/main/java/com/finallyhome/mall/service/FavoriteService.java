package com.finallyhome.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.finallyhome.mall.dto.MallDtos.FavoriteState;
import com.finallyhome.mall.dto.MallDtos.FavoriteView;
import com.finallyhome.mall.entity.Product;
import com.finallyhome.mall.entity.ProductFavorite;
import com.finallyhome.mall.mapper.ProductFavoriteMapper;
import com.finallyhome.mall.mapper.ProductMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class FavoriteService {
    private final ProductFavoriteMapper favoriteMapper;
    private final ProductMapper productMapper;

    public FavoriteService(ProductFavoriteMapper favoriteMapper, ProductMapper productMapper) {
        this.favoriteMapper = favoriteMapper;
        this.productMapper = productMapper;
    }

    public List<FavoriteView> list(Long userId) {
        return favoriteMapper.selectList(new QueryWrapper<ProductFavorite>()
                        .eq("user_id", userId)
                        .orderByDesc("created_at"))
                .stream()
                .map(this::toView)
                .filter(view -> view.productId() != null)
                .toList();
    }

    public FavoriteState state(Long userId, Long productId) {
        return new FavoriteState(isFavorite(userId, productId));
    }

    @Transactional
    public FavoriteState add(Long userId, Long productId) {
        Product product = requireVisibleProduct(productId);
        if (!isFavorite(userId, product.id)) {
            ProductFavorite favorite = new ProductFavorite();
            favorite.userId = userId;
            favorite.productId = product.id;
            favoriteMapper.insert(favorite);
        }
        return new FavoriteState(true);
    }

    @Transactional
    public FavoriteState remove(Long userId, Long productId) {
        favoriteMapper.delete(new QueryWrapper<ProductFavorite>()
                .eq("user_id", userId)
                .eq("product_id", productId));
        return new FavoriteState(false);
    }

    private boolean isFavorite(Long userId, Long productId) {
        return favoriteMapper.selectCount(new QueryWrapper<ProductFavorite>()
                .eq("user_id", userId)
                .eq("product_id", productId)) > 0;
    }

    private Product requireVisibleProduct(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null || !"ON_SHELF".equals(product.status)) {
            throw new IllegalArgumentException("商品不存在或已下架");
        }
        return product;
    }

    private FavoriteView toView(ProductFavorite favorite) {
        Product product = productMapper.selectById(favorite.productId);
        if (product == null) {
            return new FavoriteView(favorite.id, null, null, null, null, null, null, favorite.createdAt);
        }
        return new FavoriteView(
                favorite.id,
                product.id,
                product.name,
                product.imageUrl,
                product.price,
                product.sales,
                product.status,
                favorite.createdAt);
    }
}
