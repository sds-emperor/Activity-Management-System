package com.example.evomanage.domain;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Date;

/**
 * 用户实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
    private Long id;
    private String username;
    private String password; // 存储加密后密码
    private String nickname;
    private String email;
    private Integer role;    // 0=普通用户，1=管理员
    private Date createdAt;
    private Date updatedAt;
}
