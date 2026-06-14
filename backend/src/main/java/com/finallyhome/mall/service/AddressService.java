package com.finallyhome.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.finallyhome.mall.dto.MallDtos.AddressRequest;
import com.finallyhome.mall.dto.MallDtos.AddressView;
import com.finallyhome.mall.entity.UserAddress;
import com.finallyhome.mall.mapper.UserAddressMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AddressService {
    private final UserAddressMapper addressMapper;

    public AddressService(UserAddressMapper addressMapper) {
        this.addressMapper = addressMapper;
    }

    public List<AddressView> list(Long userId) {
        return addressMapper.selectList(new QueryWrapper<UserAddress>()
                        .eq("user_id", userId)
                        .orderByDesc("default_address")
                        .orderByDesc("updated_at"))
                .stream()
                .map(this::toView)
                .toList();
    }

    @Transactional
    public AddressView save(Long userId, Long id, AddressRequest request) {
        UserAddress address = id == null ? new UserAddress() : requireOwned(userId, id);
        address.userId = userId;
        address.receiverName = requireText(request.receiverName(), "请填写收货人姓名");
        address.receiverPhone = requireText(request.receiverPhone(), "请填写收货人手机号");
        address.region = requireText(request.region(), "请填写所在地区");
        address.detailAddress = requireText(request.detailAddress(), "请填写详细地址");

        boolean firstAddress = addressMapper.selectCount(new QueryWrapper<UserAddress>().eq("user_id", userId)) == 0;
        address.defaultAddress = Boolean.TRUE.equals(request.defaultAddress()) || firstAddress;
        if (address.defaultAddress) {
            clearDefault(userId);
        }

        if (id == null) {
            addressMapper.insert(address);
        } else {
            addressMapper.updateById(address);
        }
        ensureOneDefault(userId);
        return toView(addressMapper.selectById(address.id));
    }

    @Transactional
    public AddressView setDefault(Long userId, Long id) {
        UserAddress address = requireOwned(userId, id);
        clearDefault(userId);
        address.defaultAddress = true;
        addressMapper.updateById(address);
        return toView(address);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        requireOwned(userId, id);
        addressMapper.deleteById(id);
        ensureOneDefault(userId);
    }

    private UserAddress requireOwned(Long userId, Long id) {
        UserAddress address = addressMapper.selectById(id);
        if (address == null || !address.userId.equals(userId)) {
            throw new IllegalArgumentException("收货地址不存在");
        }
        return address;
    }

    private void clearDefault(Long userId) {
        addressMapper.update(null, new UpdateWrapper<UserAddress>()
                .set("default_address", false)
                .eq("user_id", userId));
    }

    private void ensureOneDefault(Long userId) {
        Long defaults = addressMapper.selectCount(new QueryWrapper<UserAddress>()
                .eq("user_id", userId)
                .eq("default_address", true));
        if (defaults > 0) {
            return;
        }
        UserAddress first = addressMapper.selectOne(new QueryWrapper<UserAddress>()
                .eq("user_id", userId)
                .orderByDesc("updated_at")
                .last("LIMIT 1"));
        if (first != null) {
            first.defaultAddress = true;
            addressMapper.updateById(first);
        }
    }

    private String requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
        return value.trim();
    }

    private AddressView toView(UserAddress address) {
        return new AddressView(
                address.id,
                address.receiverName,
                address.receiverPhone,
                address.region,
                address.detailAddress,
                address.defaultAddress,
                address.createdAt);
    }
}
