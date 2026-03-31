package com.house.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.house.common.exception.BusinessException;
import com.house.common.util.JwtUtil;
import com.house.dao.entity.UserAddress;
import com.house.dao.mapper.UserAddressMapper;
import com.house.dao.entity.User;
import com.house.dao.mapper.UserMapper;
import com.house.dto.request.LoginRequest;
import com.house.dto.request.RegisterRequest;
import com.house.dto.request.UpdateProfileRequest;
import com.house.dto.response.UserInfoDTO;
import com.house.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserAddressMapper userAddressMapper;

    @Override
    public void register(RegisterRequest request) {
        Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername()));
        if (count != null && count > 0) {
            throw new BusinessException("用户名已存在");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRole(request.getRole() == null ? 0 : request.getRole());
        user.setStatus(1);
        user.setRegisterTime(LocalDateTime.now());
        userMapper.insert(user);
    }

    @Override
    public String login(LoginRequest request) {
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, request.getUsername()));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }
        user.setLastLoginTime(LocalDateTime.now());
        userMapper.updateById(user);

        Map<String, Object> claims = new HashMap<>();
        claims.put("username", user.getUsername());
        String role;
        if (user.getRole() == 1) {
            role = "ROLE_LANDLORD";
        } else if (user.getRole() == 2) {
            role = "ROLE_ADMIN";
        } else {
            role = "ROLE_CUSTOMER";
        }
        claims.put("role", role);
        return JwtUtil.generateToken(String.valueOf(user.getId()), claims);
    }

    @Override
    public UserInfoDTO getCurrentUserInfo(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        UserInfoDTO dto = new UserInfoDTO();
        BeanUtils.copyProperties(user, dto);

        // 默认地址
        UserAddress addr = userAddressMapper.selectOne(new LambdaQueryWrapper<UserAddress>()
                .eq(UserAddress::getUserId, userId)
                .orderByDesc(UserAddress::getIsDefault)
                .orderByDesc(UserAddress::getId)
                .last("limit 1"));
        if (addr != null) {
            dto.setProvince(addr.getProvince());
            dto.setCity(addr.getCity());
            dto.setDistrict(addr.getDistrict());
            dto.setDetailAddress(addr.getDetailAddress());
            dto.setDefaultAddress(addr.getIsDefault());
        }
        return dto;
    }

    @Override
    public IPage<User> adminListUsers(int pageNo, int pageSize, Integer role, Integer status) {
        Page<User> page = new Page<>(pageNo, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        if (role != null) {
            wrapper.eq(User::getRole, role);
        } else {
            // 默认排除管理员
            wrapper.ne(User::getRole, 2);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        wrapper.orderByDesc(User::getRegisterTime);
        return userMapper.selectPage(page, wrapper);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Override
    public void updateRole(Long id, Integer role) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setRole(role);
        userMapper.updateById(user);
    }

    @Override
    public void updateProfile(Long userId, UpdateProfileRequest request) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (StringUtils.hasText(request.getUsername())) {
            String newUsername = request.getUsername().trim();
            if (newUsername.isEmpty()) {
                throw new BusinessException("用户名不能为空");
            }
            if (!newUsername.equals(user.getUsername())) {
                Long count = userMapper.selectCount(new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, newUsername)
                        .ne(User::getId, userId));
                if (count != null && count > 0) {
                    throw new BusinessException("用户名已被使用");
                }
                user.setUsername(newUsername);
            }
        }
        user.setNickname(request.getNickname());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setRealName(request.getRealName());
        user.setIdCard(request.getIdCard());
        userMapper.updateById(user);

        boolean hasAddress = StringUtils.hasText(request.getProvince())
                || StringUtils.hasText(request.getCity())
                || StringUtils.hasText(request.getDistrict())
                || StringUtils.hasText(request.getDetailAddress());
        if (hasAddress) {
            UserAddress addr = userAddressMapper.selectOne(new LambdaQueryWrapper<UserAddress>()
                    .eq(UserAddress::getUserId, userId)
                    .orderByDesc(UserAddress::getIsDefault)
                    .orderByDesc(UserAddress::getId)
                    .last("limit 1"));
            if (addr == null) {
                addr = new UserAddress();
                addr.setUserId(userId);
            }
            addr.setContactName(StringUtils.hasText(request.getRealName()) ? request.getRealName()
                    : (StringUtils.hasText(request.getNickname()) ? request.getNickname() : "用户"));
            addr.setContactPhone(request.getPhone() == null ? "" : request.getPhone());
            addr.setProvince(request.getProvince());
            addr.setCity(request.getCity());
            addr.setDistrict(request.getDistrict());
            addr.setDetailAddress(request.getDetailAddress());
            int isDefault = Boolean.TRUE.equals(request.getDefaultAddress()) ? 1 : 0;
            addr.setIsDefault(isDefault);

            if (addr.getId() == null) {
                userAddressMapper.insert(addr);
            } else {
                userAddressMapper.updateById(addr);
            }
            if (isDefault == 1) {
                // 同一用户只允许一个默认地址
                userAddressMapper.update(null, new com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper<UserAddress>()
                        .eq(UserAddress::getUserId, userId)
                        .ne(UserAddress::getId, addr.getId())
                        .set(UserAddress::getIsDefault, 0));
            }
        }
    }

    @Override
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("旧密码错误");
        }
        if (passwordEncoder.matches(newPassword, user.getPassword())) {
            throw new BusinessException("新密码不能与旧密码相同");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
    }
}

