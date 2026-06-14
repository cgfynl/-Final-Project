package com.finallyhome.mall.controller;

import com.finallyhome.mall.common.ApiResponse;
import com.finallyhome.mall.dto.MallDtos.BrowseHistoryView;
import com.finallyhome.mall.security.SecurityUtils;
import com.finallyhome.mall.service.BrowseHistoryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/browse-histories")
public class BrowseHistoryController {
    private final BrowseHistoryService browseHistoryService;

    public BrowseHistoryController(BrowseHistoryService browseHistoryService) {
        this.browseHistoryService = browseHistoryService;
    }

    @GetMapping
    public ApiResponse<List<BrowseHistoryView>> list() {
        return ApiResponse.ok(browseHistoryService.list(SecurityUtils.currentUserId()));
    }
}
