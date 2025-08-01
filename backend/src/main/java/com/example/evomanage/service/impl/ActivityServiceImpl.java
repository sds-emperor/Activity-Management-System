package com.example.evomanage.service.impl;

import com.example.evomanage.domain.Activity;
import com.example.evomanage.mapper.ActivityMapper;
import com.example.evomanage.service.ActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

/**
 * 活动 Service 实现（加入 Redis 缓存）
 */
@Service
public class ActivityServiceImpl implements ActivityService {

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    private static final String ACTIVITY_CACHE_PREFIX = "activity::";

    @Override
    public Activity createActivity(Activity activity) {
        Activity saved = activityMapper.insert(activity) > 0 ? activity : null;
        // 同时可将活动写入缓存
        if (saved != null) {
            String key = ACTIVITY_CACHE_PREFIX + saved.getId();
            redisTemplate.opsForValue().set(key, saved, Duration.ofHours(1));
        }
        return saved;
    }

    @Override
    public void updateActivity(Activity activity) {
        activityMapper.update(activity);
        // 更新缓存
        String key = ACTIVITY_CACHE_PREFIX + activity.getId();
        redisTemplate.opsForValue().set(key, activity, Duration.ofHours(1));
    }

    @Override
    public void deleteActivity(Long activityId) {
        activityMapper.deleteById(activityId);
        // 删除缓存
        String key = ACTIVITY_CACHE_PREFIX + activityId;
        redisTemplate.delete(key);
    }

    @Override
    public Activity getActivityById(Long activityId) {
        String key = ACTIVITY_CACHE_PREFIX + activityId;
        Activity cached = (Activity) redisTemplate.opsForValue().get(key);
        if (cached != null) {
            return cached;
        }
        Activity activity = activityMapper.selectById(activityId);
        if (activity != null) {
            redisTemplate.opsForValue().set(key, activity, Duration.ofHours(1));
        }
        return activity;
    }

    @Override
    public List<Activity> getAllActivities() {
        return activityMapper.selectAll();
    }

    @Override
    public List<Activity> searchActivities(String keyword) {
        return activityMapper.searchByKeyword(keyword);
    }
}
