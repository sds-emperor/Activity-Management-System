package com.example.evomanage.domain;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Date;

/**
 * 活动实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Activity {
    private Long id;
    private String title;
    private String description;
    private String location;
    private Date startTime;
    private Date endTime;
    private Date deadline;
    private Integer capacity;
    private Long createdBy;  // 管理员ID
    private Date createdAt;
    private Date updatedAt;
}
