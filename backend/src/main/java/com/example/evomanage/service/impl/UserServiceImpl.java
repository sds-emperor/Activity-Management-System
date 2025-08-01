package com.example.evomanage.service.impl;

import com.example.evomanage.domain.User;
import com.example.evomanage.dto.LoginDTO;
import com.example.evomanage.dto.RegisterDTO;
import com.example.evomanage.exception.BusinessException;
import com.example.evomanage.mapper.UserMapper;
import com.example.evomanage.service.UserService;
import com.example.evomanage.util.JWTUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    // 密码加密
    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public User register(RegisterDTO registerDTO) {
        // 检查用户名是否存在
        User existing = userMapper.selectByUsername(registerDTO.getUsername());
        if (existing != null) {
            throw new BusinessException(1004, "用户名已存在", 400);
        }
        // 构建新用户
        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setNickname(registerDTO.getNickname());
        user.setEmail(registerDTO.getEmail());
        user.setRole(0); // 普通用户
        userMapper.insert(user);
        return user;
    }

    @Override
    public String login(LoginDTO loginDTO) {
        // 验证用户名/密码
        User user = userMapper.selectByUsername(loginDTO.getUsername());
        if (user == null) {
            throw BusinessException.loginFailed();
        }
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw BusinessException.loginFailed();
        }
        // 生成 JWT
        return JWTUtil.generateToken(user);
    }

    @Override
    public User findByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    @Override
    public List<User> getAllUsers() {
        return userMapper.selectAll();
    }

    @Override
    public void deleteUser(Long userId) {
        userMapper.deleteById(userId);
    }
}
