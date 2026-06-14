package com.finallyhome.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.finallyhome.mall.dto.MallDtos.BrowseHistoryView;
import com.finallyhome.mall.entity.BrowseHistory;
import com.finallyhome.mall.entity.Product;
import com.finallyhome.mall.mapper.BrowseHistoryMapper;
import com.finallyhome.mall.mapper.ProductMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BrowseHistoryService {
    private final BrowseHistoryMapper historyMapper;
    private final ProductMapper productMapper;

    public BrowseHistoryService(BrowseHistoryMapper historyMapper, ProductMapper productMapper) {
        this.historyMapper = historyMapper;
        this.productMapper = productMapper;
    }

    @Transactional
    public void record(Long userId, Long productId) {
        if (userId == null) {
            return;
        }
        BrowseHistory history = historyMapper.selectOne(new QueryWrapper<BrowseHistory>()
                .eq("user_id", userId)
                .eq("product_id", productId));
        if (history == null) {
            history = new BrowseHistory();
            history.userId = userId;
            history.productId = productId;
            historyMapper.insert(history);
        } else {
            history.viewedAt = LocalDateTime.now();
            historyMapper.updateById(history);
        }
    }

    public List<BrowseHistoryView> list(Long userId) {
        return historyMapper.selectList(new QueryWrapper<BrowseHistory>()
                        .eq("user_id", userId)
                        .orderByDesc("viewed_at"))
                .stream()
                .map(this::toView)
                .filter(view -> view.productId() != null)
                .toList();
    }

    private BrowseHistoryView toView(BrowseHistory history) {
        Product product = productMapper.selectById(history.productId);
        if (product == null) {
            return new BrowseHistoryView(history.id, null, null, null, null, null, null, history.viewedAt);
        }
        return new BrowseHistoryView(history.id, product.id, product.name, product.imageUrl, product.price, product.sales, product.status, history.viewedAt);
    }
}
