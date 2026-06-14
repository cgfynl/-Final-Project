package com.finallyhome.mall.controller;

import com.finallyhome.mall.common.ApiResponse;
import com.finallyhome.mall.dto.MallDtos.AddressRequest;
import com.finallyhome.mall.dto.MallDtos.AddressView;
import com.finallyhome.mall.security.SecurityUtils;
import com.finallyhome.mall.service.AddressService;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {
    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    @GetMapping
    public ApiResponse<List<AddressView>> list() {
        return ApiResponse.ok(addressService.list(SecurityUtils.currentUserId()));
    }

    @PostMapping
    public ApiResponse<AddressView> create(@RequestBody AddressRequest request) {
        return ApiResponse.ok(addressService.save(SecurityUtils.currentUserId(), null, request));
    }

    @PutMapping("/{id}")
    public ApiResponse<AddressView> update(@PathVariable Long id, @RequestBody AddressRequest request) {
        return ApiResponse.ok(addressService.save(SecurityUtils.currentUserId(), id, request));
    }

    @PutMapping("/{id}/default")
    public ApiResponse<AddressView> setDefault(@PathVariable Long id) {
        return ApiResponse.ok(addressService.setDefault(SecurityUtils.currentUserId(), id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        addressService.delete(SecurityUtils.currentUserId(), id);
        return ApiResponse.ok(null);
    }
}
