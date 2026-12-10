package com.study.mybatisplus.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.spring.service.IService;
import com.study.mybatisplus.dto.UserCreateDTO;
import com.study.mybatisplus.dto.UserQueryDTO;
import com.study.mybatisplus.dto.UserUpdateDTO;
import com.study.mybatisplus.entity.User;
import com.study.mybatisplus.vo.UserVO;

import java.util.List;

public interface UserService extends IService<User> {
    // 统计指定年龄区间的用户数量
    long countByAgeRange(
            Integer minAge,
            Integer maxAge);

        // 创建用户
        boolean createUser(UserCreateDTO dto);

        // 更新用户
        boolean updateUser(UserUpdateDTO dto);

        // 删除用户
        boolean deleteUser(Long id);
        
        // 查询用户
        UserVO getUserById(Long id);

        UserVO getUserDetail(Long id);

        // 查询用户列表
        List<UserVO> getUserList();

        // 查询用户分页
        IPage<UserVO> getUserPage(UserQueryDTO dto);
}
