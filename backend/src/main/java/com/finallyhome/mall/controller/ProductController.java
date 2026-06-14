package com.finallyhome.mall.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.finallyhome.mall.common.ApiResponse;
import com.finallyhome.mall.entity.Category;
import com.finallyhome.mall.entity.Product;
import com.finallyhome.mall.security.SecurityUtils;
import com.finallyhome.mall.service.BrowseHistoryService;
import com.finallyhome.mall.service.ProductService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class ProductController {
    private final ProductService productService;
    private final BrowseHistoryService browseHistoryService;

    public ProductController(ProductService productService, BrowseHistoryService browseHistoryService) {
        this.productService = productService;
        this.browseHistoryService = browseHistoryService;
    }

    @GetMapping("/categories")
    public ApiResponse<List<Category>> categories() {
        return ApiResponse.ok(productService.enabledCategories());
    }

    @GetMapping("/products")
    public ApiResponse<IPage<Product>> products(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String sort,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size) {
        return ApiResponse.ok(productService.page(categoryId, keyword, sort, page, size));
    }

    @GetMapping("/products/{id}")
    public ApiResponse<Product> detail(@PathVariable Long id) {
        Product product = productService.detail(id);
        browseHistoryService.record(SecurityUtils.currentUserIdOrNull(), id);
        return ApiResponse.ok(product);
    }
}
