package com.finallyhome.mall.controller;

import com.finallyhome.mall.common.ApiResponse;
import com.finallyhome.mall.dto.MallDtos.GroupDealView;
import com.finallyhome.mall.security.SecurityUtils;
import com.finallyhome.mall.service.GroupDealService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/groups")
public class GroupDealController {
    private final GroupDealService groupDealService;

    public GroupDealController(GroupDealService groupDealService) {
        this.groupDealService = groupDealService;
    }

    @GetMapping("/products/{productId}")
    public ApiResponse<List<GroupDealView>> openGroups(@PathVariable Long productId) {
        return ApiResponse.ok(groupDealService.openGroups(productId, SecurityUtils.currentUserIdOrNull()));
    }

    @GetMapping("/mine")
    public ApiResponse<List<GroupDealView>> myGroups() {
        return ApiResponse.ok(groupDealService.myGroups(SecurityUtils.currentUserId()));
    }

    @PostMapping("/products/{productId}")
    public ApiResponse<GroupDealView> create(@PathVariable Long productId) {
        return ApiResponse.ok(groupDealService.create(SecurityUtils.currentUserId(), productId));
    }

    @PostMapping("/{groupId}/join")
    public ApiResponse<GroupDealView> join(@PathVariable Long groupId) {
        return ApiResponse.ok(groupDealService.join(SecurityUtils.currentUserId(), groupId));
    }
}
