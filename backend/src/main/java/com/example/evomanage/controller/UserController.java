package com.example.evomanage.controller;

import com.example.evomanage.domain.User;
import com.example.evomanage.service.UserService;
import com.example.evomanage.util.ResponseUtil;
import com.example.evomanage.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

/**
 * 用户相关接口
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 普通用户：获取自己的信息（无需传 userId，从 Token 中获取）
     * GET /api/users/me
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<User>> getCurrentUser(@AuthenticationPrincipal Principal principal) {
        // principal.getName() 返回 username
        User user = userService.findByUsername(principal.getName());
        return ResponseUtil.ok(user);
    }

    /**
     * 管理员：查询所有用户
     * GET /api/users
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseUtil.ok(users);
    }

    /**
     * 管理员：删除用户
     * DELETE /api/users/{id}
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<String>> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseUtil.ok("删除用户成功", null);
    }
}
