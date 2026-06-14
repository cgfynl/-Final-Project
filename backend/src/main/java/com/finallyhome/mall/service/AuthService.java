package com.finallyhome.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.finallyhome.mall.dto.AuthDtos.LoginRequest;
import com.finallyhome.mall.dto.AuthDtos.LoginResponse;
import com.finallyhome.mall.dto.AuthDtos.RegisterRequest;
import com.finallyhome.mall.dto.AuthDtos.UserView;
import com.finallyhome.mall.entity.User;
import com.finallyhome.mall.mapper.UserMapper;
import com.finallyhome.mall.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserMapper userMapper, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.userMapper = userMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public LoginResponse login(LoginRequest request) {
        User user = userMapper.selectOne(new QueryWrapper<User>().eq("username", request.username()));
        if (user == null || !passwordEncoder.matches(request.password(), user.password)) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        if (!"ACTIVE".equals(user.status)) {
            throw new IllegalArgumentException("账号已被禁用");
        }
        return new LoginResponse(jwtService.generate(user.id, user.username, user.role), toView(user));
    }

    public UserView register(RegisterRequest request) {
        Long count = userMapper.selectCount(new QueryWrapper<User>().eq("username", request.username()));
        if (count > 0) {
            throw new IllegalArgumentException("用户名已存在");
        }
        User user = new User();
        user.username = request.username();
        user.password = passwordEncoder.encode(request.password());
        user.nickname = request.nickname();
        user.role = "USER";
        user.status = "ACTIVE";
        userMapper.insert(user);
        return toView(user);
    }

    public UserView currentUser(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return toView(user);
    }

    @org.springframework.transaction.annotation.Transactional
    public UserView updateProfile(Long userId, com.finallyhome.mall.dto.AuthDtos.ProfileUpdateRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (request.nickname() != null && !request.nickname().isBlank()) {
            user.nickname = request.nickname();
        }
        if (request.password() != null && !request.password().isBlank()) {
            user.password = passwordEncoder.encode(request.password());
        }
        userMapper.updateById(user);
        return toView(user);
    }

    public UserView toView(User user) {
        return new UserView(user.id, user.username, user.nickname, user.role, user.status);
    }
}
