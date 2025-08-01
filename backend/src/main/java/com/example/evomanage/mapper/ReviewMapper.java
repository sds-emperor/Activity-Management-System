package com.example.evomanage.mapper;

import com.example.evomanage.domain.Review;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ReviewMapper {

    int insert(Review review);

    List<Review> selectByActivityId(@Param("activityId") Long activityId);

    // 计算某活动的平均评分
    @Select("SELECT AVG(rating) FROM review WHERE activity_id = #{activityId}")
    Double selectAvgRatingByActivityId(@Param("activityId") Long activityId);

    // 其他 CRUD 可按需补充
}
