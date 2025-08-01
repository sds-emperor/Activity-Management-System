package com.example.evomanage.service;

import com.example.evomanage.domain.Registration;

import java.util.List;

public interface RegistrationService {

    // 用户报名
    void apply(Long userId, Long activityId);

    // 管理员审核
    void review(Long registrationId, Integer status, Long adminId);

    // 查询用户报名记录
    List<Registration> getRegistrationsByUser(Long userId);

    // 查询活动报名记录（管理员）
    List<Registration> getRegistrationsByActivity(Long activityId);
}
