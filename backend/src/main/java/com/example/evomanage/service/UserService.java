package com.example.evomanage.service;

import com.example.evomanage.domain.User;
import com.example.evomanage.dto.LoginDTO;
import com.example.evomanage.dto.RegisterDTO;

import java.util.List;

public interface UserService {
    // 注册
    User register(RegisterDTO registerDTO);

    // 登录（返回 JWT Token）
    String login(LoginDTO loginDTO);

    // 根据用户名查询用户
    User findByUsername(String username);

    // 查询所有用户（仅管理员可用）
    List<User> getAllUsers();

    // 根据ID删除用户（管理员）
    void deleteUser(Long userId);
}
