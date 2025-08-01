package com.example.evomanage.service;

import com.example.evomanage.domain.Review;

import java.util.List;

public interface ReviewService {

    // 提交评论
    void submitReview(Review review);

    // 查询某活动下所有评论
    List<Review> getReviewsByActivity(Long activityId);

    // 获取活动平均评分
    Double getAvgRating(Long activityId);
}
