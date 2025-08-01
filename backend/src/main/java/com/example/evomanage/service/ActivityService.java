package com.example.evomanage.service;

import com.example.evomanage.domain.Activity;

import java.util.List;

public interface ActivityService {

    // 发布活动（管理员）
    Activity createActivity(Activity activity);

    // 修改活动（管理员，仅可修改未开始或已结束且无报名用户的活动，可自行业务扩展）
    void updateActivity(Activity activity);

    // 删除活动（管理员，可设定只有无报名或审核状态为待审核时可删除）
    void deleteActivity(Long activityId);

    // 根据 ID 查询活动详情（所有用户可见）
    Activity getActivityById(Long activityId);

    // 查询所有活动（分页/排序可自行扩展）
    List<Activity> getAllActivities();

    // 根据关键词搜索
    List<Activity> searchActivities(String keyword);
}
