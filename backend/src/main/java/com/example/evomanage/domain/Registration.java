package com.example.evomanage.domain;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Date;

/**
 * 报名实体类
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Registration {
    private Long id;
    private Long userId;
    private Long activityId;
    private Integer status;      // 0=待审核，1=已通过，2=已拒绝
    private Date appliedAt;
    private Date reviewedAt;
    private Long reviewedBy;     // 管理员ID
}
