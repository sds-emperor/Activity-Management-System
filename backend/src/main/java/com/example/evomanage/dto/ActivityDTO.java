package com.example.evomanage.dto;

import lombok.Data;

import javax.validation.constraints.Future;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.Date;

/**
 * 活动发布/修改 DTO
 */
@Data
public class ActivityDTO {
    @NotBlank(message = "活动标题不能为空")
    private String title;

    @NotBlank(message = "活动描述不能为空")
    private String description;

    @NotBlank(message = "活动地点不能为空")
    private String location;

    @NotNull(message = "开始时间不能为空")
    private Date startTime;

    @NotNull(message = "结束时间不能为空")
    private Date endTime;

    @NotNull(message = "报名截止时间不能为空")
    @Future(message = "报名截止时间必须是未来时间")
    private Date deadline;

    @NotNull(message = "人数上限不能为空")
    private Integer capacity;
}
