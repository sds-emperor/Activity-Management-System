package com.example.evomanage.mapper;

import com.example.evomanage.domain.Activity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ActivityMapper {

    int insert(Activity activity);

    int deleteById(Long id);

    int update(Activity activity);

    Activity selectById(Long id);

    List<Activity> selectAll();

    // 根据关键词模糊查询（标题、描述）
    List<Activity> searchByKeyword(@Param("keyword") String keyword);
}
