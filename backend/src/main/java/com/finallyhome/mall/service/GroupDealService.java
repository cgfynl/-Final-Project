package com.finallyhome.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.finallyhome.mall.dto.MallDtos.GroupDealView;
import com.finallyhome.mall.entity.Product;
import com.finallyhome.mall.entity.ProductGroup;
import com.finallyhome.mall.entity.ProductGroupMember;
import com.finallyhome.mall.entity.User;
import com.finallyhome.mall.mapper.ProductGroupMapper;
import com.finallyhome.mall.mapper.ProductGroupMemberMapper;
import com.finallyhome.mall.mapper.ProductMapper;
import com.finallyhome.mall.mapper.UserMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GroupDealService {
    private final ProductGroupMapper groupMapper;
    private final ProductGroupMemberMapper memberMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;

    public GroupDealService(ProductGroupMapper groupMapper, ProductGroupMemberMapper memberMapper, ProductMapper productMapper, UserMapper userMapper) {
        this.groupMapper = groupMapper;
        this.memberMapper = memberMapper;
        this.productMapper = productMapper;
        this.userMapper = userMapper;
    }

    public List<GroupDealView> openGroups(Long productId, Long viewerUserId) {
        expireTimeoutGroups(productId);
        return groupMapper.selectList(new QueryWrapper<ProductGroup>()
                        .eq("product_id", productId)
                        .eq("status", "OPEN")
                        .gt("expire_at", LocalDateTime.now())
                        .orderByAsc("expire_at"))
                .stream()
                .map(group -> toView(group, viewerUserId))
                .toList();
    }

    public List<GroupDealView> myGroups(Long userId) {
        List<Long> groupIds = memberMapper.selectList(new QueryWrapper<ProductGroupMember>()
                        .eq("user_id", userId)
                        .orderByDesc("created_at"))
                .stream()
                .map(member -> member.groupId)
                .distinct()
                .toList();
        if (groupIds.isEmpty()) {
            return List.of();
        }
        return groupMapper.selectList(new QueryWrapper<ProductGroup>()
                        .in("id", groupIds)
                        .orderByDesc("created_at"))
                .stream()
                .map(group -> toView(group, userId))
                .toList();
    }

    @Transactional
    public GroupDealView create(Long userId, Long productId) {
        Product product = requireVisibleProduct(productId);
        ProductGroup group = new ProductGroup();
        group.productId = product.id;
        group.leaderUserId = userId;
        group.requiredPeople = 2;
        group.joinedPeople = 1;
        group.status = "OPEN";
        group.expireAt = LocalDateTime.now().plusHours(24);
        groupMapper.insert(group);

        ProductGroupMember member = new ProductGroupMember();
        member.groupId = group.id;
        member.userId = userId;
        memberMapper.insert(member);
        return toView(groupMapper.selectById(group.id), userId);
    }

    @Transactional
    public GroupDealView join(Long userId, Long groupId) {
        ProductGroup group = groupMapper.selectById(groupId);
        if (group == null) {
            throw new IllegalArgumentException("拼单不存在");
        }
        if (!"OPEN".equals(group.status) || group.expireAt.isBefore(LocalDateTime.now())) {
            group.status = "EXPIRED";
            groupMapper.updateById(group);
            throw new IllegalArgumentException("拼单已失效");
        }
        requireVisibleProduct(group.productId);
        boolean existed = memberMapper.selectCount(new QueryWrapper<ProductGroupMember>()
                .eq("group_id", group.id)
                .eq("user_id", userId)) > 0;
        if (!existed) {
            ProductGroupMember member = new ProductGroupMember();
            member.groupId = group.id;
            member.userId = userId;
            memberMapper.insert(member);
            group.joinedPeople = group.joinedPeople + 1;
        }
        if (group.joinedPeople >= group.requiredPeople) {
            group.status = "SUCCESS";
        }
        groupMapper.updateById(group);
        return toView(group, userId);
    }

    private void expireTimeoutGroups(Long productId) {
        List<ProductGroup> groups = groupMapper.selectList(new QueryWrapper<ProductGroup>()
                .eq("product_id", productId)
                .eq("status", "OPEN")
                .le("expire_at", LocalDateTime.now()));
        for (ProductGroup group : groups) {
            group.status = "EXPIRED";
            groupMapper.updateById(group);
        }
    }

    private Product requireVisibleProduct(Long productId) {
        Product product = productMapper.selectById(productId);
        if (product == null || !"ON_SHELF".equals(product.status)) {
            throw new IllegalArgumentException("商品不存在或已下架");
        }
        return product;
    }

    private GroupDealView toView(ProductGroup group, Long viewerUserId) {
        Product product = productMapper.selectById(group.productId);
        User leader = userMapper.selectById(group.leaderUserId);
        List<ProductGroupMember> members = memberMapper.selectList(new QueryWrapper<ProductGroupMember>()
                .eq("group_id", group.id)
                .orderByAsc("created_at"));
        List<String> nicknames = members.stream()
                .map(member -> userMapper.selectById(member.userId))
                .map(user -> user == null ? "匿名用户" : user.nickname)
                .toList();
        boolean joined = viewerUserId != null && members.stream().anyMatch(member -> viewerUserId.equals(member.userId));
        int remaining = Math.max(0, group.requiredPeople - group.joinedPeople);
        return new GroupDealView(
                group.id,
                group.productId,
                product == null ? "未知商品" : product.name,
                leader == null ? "匿名团长" : leader.nickname,
                group.requiredPeople,
                group.joinedPeople,
                remaining,
                group.status,
                group.expireAt,
                joined,
                nicknames);
    }
}
