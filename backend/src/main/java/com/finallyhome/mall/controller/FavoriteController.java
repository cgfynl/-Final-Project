package com.finallyhome.mall.controller;

import com.finallyhome.mall.common.ApiResponse;
import com.finallyhome.mall.dto.MallDtos.FavoriteState;
import com.finallyhome.mall.dto.MallDtos.FavoriteView;
import com.finallyhome.mall.security.SecurityUtils;
import com.finallyhome.mall.service.FavoriteService;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {
    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public ApiResponse<List<FavoriteView>> list() {
        return ApiResponse.ok(favoriteService.list(SecurityUtils.currentUserId()));
    }

    @GetMapping("/{productId}")
    public ApiResponse<FavoriteState> state(@PathVariable Long productId) {
        return ApiResponse.ok(favoriteService.state(SecurityUtils.currentUserId(), productId));
    }

    @PostMapping("/{productId}")
    public ApiResponse<FavoriteState> add(@PathVariable Long productId) {
        return ApiResponse.ok(favoriteService.add(SecurityUtils.currentUserId(), productId));
    }

    @DeleteMapping("/{productId}")
    public ApiResponse<FavoriteState> remove(@PathVariable Long productId) {
        return ApiResponse.ok(favoriteService.remove(SecurityUtils.currentUserId(), productId));
    }
}
