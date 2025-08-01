package com.example.evomanage.controller;

import com.example.evomanage.domain.Review;
import com.example.evomanage.service.ReviewService;
import com.example.evomanage.util.ResponseUtil;
import com.example.evomanage.util.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Date;
import java.util.List;

/**
 * 活动评论接口（加分功能）
 */
@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    /**
     * 用户提交评论
     * POST /api/reviews/{activityId}
     */
    @PostMapping("/{activityId}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<ApiResponse<String>> submitReview(@PathVariable Long activityId,
                                                            @RequestParam Integer rating,
                                                            @RequestParam(required = false) String comment,
                                                            @AuthenticationPrincipal Principal principal) {
        Long userId = Long.parseLong(principal.getName());
        Review review = new Review();
        review.setUserId(userId);
        review.setActivityId(activityId);
        review.setRating(rating);
        review.setComment(comment);
        review.setCreatedAt(new Date());
        reviewService.submitReview(review);
        return ResponseUtil.ok("评论提交成功", null);
    }

    /**
     * 查看某活动所有评论
     * GET /api/reviews/{activityId}
     */
    @GetMapping("/{activityId}")
    public ResponseEntity<ApiResponse<Object>> getReviewsByActivity(@PathVariable Long activityId) {
        List<Review> reviews = reviewService.getReviewsByActivity(activityId);
        Double avg = reviewService.getAvgRating(activityId);
        return ResponseUtil.ok("查询成功", new Object() {
            public List<Review> list = reviews;
            public Double average = avg;
        });
    }
}
