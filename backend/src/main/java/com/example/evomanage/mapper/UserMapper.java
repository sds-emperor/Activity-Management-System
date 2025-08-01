package com.example.evomanage.mapper;

import com.example.evomanage.domain.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 用户 Mapper 接口
 */
@Mapper
public interface UserMapper {

    int insert(User user);

    int deleteById(Long id);

    int update(User user);

    User selectById(Long id);

    User selectByUsername(@Param("username") String username);

    List<User> selectAll();
}
