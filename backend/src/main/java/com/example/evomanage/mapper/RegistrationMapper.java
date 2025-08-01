package com.example.evomanage.mapper;

import com.example.evomanage.domain.Registration;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface RegistrationMapper {

    int insert(Registration registration);

    int update(Registration registration);

    Registration selectById(Long id);

    // 查用户报名记录
    List<Registration> selectByUserId(@Param("userId") Long userId);

    // 查活动报名记录
    List<Registration> selectByActivityId(@Param("activityId") Long activityId);

    // 删除报名记录（管理员撤销或用户取消）
    int deleteById(Long id);
}
