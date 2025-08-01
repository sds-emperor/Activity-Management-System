package com.example.evomanage.domain;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Date;

/**
 * 活动评论实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Review {
    private Long id;
    private Long userId;
    private Long activityId;
    private Integer rating;      // 1-5 分
    private String comment;
    private Date createdAt;
}
