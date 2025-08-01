package com.example.evomanage.service.impl;

import com.example.evomanage.domain.Review;
import com.example.evomanage.mapper.ReviewMapper;
import com.example.evomanage.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;

    @Override
    public void submitReview(Review review) {
        reviewMapper.insert(review);
    }

    @Override
    public List<Review> getReviewsByActivity(Long activityId) {
        return reviewMapper.selectByActivityId(activityId);
    }

    @Override
    public Double getAvgRating(Long activityId) {
        return reviewMapper.selectAvgRatingByActivityId(activityId);
    }
}
