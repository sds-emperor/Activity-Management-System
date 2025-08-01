package com.example.evomanage.controller;

import com.example.evomanage.dto.LoginDTO;
import com.example.evomanage.dto.RegisterDTO;
import com.example.evomanage.domain.User;
import com.example.evomanage.service.UserService;
import com.example.evomanage.util.ResponseUtil;
import com.example.evomanage.util.ApiResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

/**
 * 认证相关接口：注册、登录
 */
@RestController
@RequestMapping("/api/auth")
@Validated
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private UserService userService;

    /**
     * 用户注册
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<User>> register(@RequestBody @Valid RegisterDTO registerDTO) {
        logger.info("Attempting registration for user: {}", registerDTO.getUsername());
        User user = userService.register(registerDTO);
        logger.info("Registration successful for user: {}", user.getUsername());
        return ResponseUtil.ok("注册成功", user);
    }

    /**
     * 用户登录，返回 JWT Token
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<String>> login(@RequestBody @Valid LoginDTO loginDTO) {
        logger.info("Attempting login for user: {}", loginDTO.getUsername());
        String token = userService.login(loginDTO);
        logger.info("Login successful for user: {}", loginDTO.getUsername());
        return ResponseUtil.ok("登录成功", token);
    }
}
