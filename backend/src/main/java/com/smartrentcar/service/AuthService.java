package com.smartrentcar.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smartrentcar.common.BusinessException;
import com.smartrentcar.domain.constant.Roles;
import com.smartrentcar.domain.constant.Statuses;
import com.smartrentcar.domain.entity.Merchant;
import com.smartrentcar.domain.entity.Store;
import com.smartrentcar.domain.entity.User;
import com.smartrentcar.dto.auth.AuthResponse;
import com.smartrentcar.dto.auth.LoginRequest;
import com.smartrentcar.dto.auth.RegisterRequest;
import com.smartrentcar.mapper.MerchantMapper;
import com.smartrentcar.mapper.StoreMapper;
import com.smartrentcar.mapper.UserMapper;
import com.smartrentcar.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserMapper userMapper;
    private final MerchantMapper merchantMapper;
    private final StoreMapper storeMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername())) > 0) {
            throw new BusinessException("用户名已存在");
        }
        String role = StringUtils.hasText(request.getRole()) ? request.getRole() : Roles.USER;
        if (!Roles.USER.equals(role) && !Roles.MERCHANT.equals(role)) {
            throw new BusinessException("注册角色只支持 USER 或 MERCHANT");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setNickname(request.getNickname());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setRole(role);
        user.setStatus(Statuses.ACTIVE);
        userMapper.insert(user);

        if (Roles.MERCHANT.equals(role)) {
            Merchant merchant = new Merchant();
            merchant.setUserId(user.getId());
            merchant.setCompanyName(StringUtils.hasText(request.getCompanyName()) ? request.getCompanyName() : request.getNickname() + "租赁门店");
            merchant.setContactName(request.getNickname());
            merchant.setPhone(request.getPhone());
            merchant.setLicenseNo("DEMO-" + user.getId());
            merchant.setStatus(Statuses.APPROVED);
            merchantMapper.insert(merchant);

            Store store = new Store();
            store.setMerchantId(merchant.getId());
            store.setName(merchant.getCompanyName());
            store.setCity("上海");
            store.setAddress("上海市浦东新区智慧出行示范店");
            store.setPhone(request.getPhone());
            storeMapper.insert(store);
        }
        user.setPassword(null);
        return new AuthResponse(jwtService.createToken(user), user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, request.getUsername()));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        if (!Statuses.ACTIVE.equals(user.getStatus())) {
            throw new BusinessException("账号已被禁用");
        }
        String token = jwtService.createToken(user);
        user.setPassword(null);
        return new AuthResponse(token, user);
    }

    public User me(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(null);
        return user;
    }
}

