package com.study.mybatisplus.service.impl;

import com.baomidou.mybatisplus.spring.service.impl.ServiceImpl;
import com.study.mybatisplus.entity.User;
import com.study.mybatisplus.mapper.UserMapper;
import com.study.mybatisplus.service.UserService;
import org.springframework.stereotype.Service;
import com.study.mybatisplus.dto.UserCreateDTO;
import com.study.mybatisplus.dto.UserUpdateDTO;
import com.study.mybatisplus.dto.UserQueryDTO;
import com.study.mybatisplus.vo.UserVO;
import java.util.List;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import com.study.mybatisplus.exception.BusinessException;

@Service
public class UserServiceImpl
        extends ServiceImpl<UserMapper, User>
        implements UserService {
    @Override
    public boolean createUser(UserCreateDTO dto) {

        if (dto.getName() == null
                || dto.getName().isBlank()) {

            throw new BusinessException(
                    400,
                    "用户姓名不能为空");
        }

        if (dto.getAge() == null
                || dto.getAge() < 0
                || dto.getAge() > 150) {

            throw new BusinessException(
                    400,
                    "用户年龄不合法");
        }

        if (dto.getEmail() == null
                || dto.getEmail().isBlank()) {

            throw new BusinessException(
                    400,
                    "邮箱不能为空");
        }

        // 查询邮箱是否已经存在
        boolean exists = this.lambdaQuery()
                .eq(User::getEmail, dto.getEmail())
                .exists();

        if (exists) {
            throw new BusinessException(
                    409,
                    "该邮箱已经存在");
        }

        User user = new User();
        BeanUtils.copyProperties(dto, user);

        boolean success = this.save(user);
        if (!success) {
            throw new BusinessException(
                    500,
                    "新增用户失败");
        }

        return true;
    }

    @Override
    public boolean updateUser(UserUpdateDTO dto) {
        if (dto.getId() == null) {
            throw new RuntimeException("ID不能为空");
        }
        boolean hasName = dto.getName() != null && !dto.getName().isBlank();
        boolean hasAge = dto.getAge() != null;
        boolean hasEmail = dto.getEmail() != null && !dto.getEmail().isBlank();
        if (!hasName && !hasAge && !hasEmail) {
            throw new RuntimeException("至少需要更新一个字段");
        }
        return this.lambdaUpdate()
                .eq(User::getId, dto.getId())
                .set(hasName, User::getName, dto.getName())
                .set(hasAge, User::getAge, dto.getAge())
                .set(hasEmail, User::getEmail, dto.getEmail())
                .update();
    }

    @Override
    public boolean deleteUser(Long id) {
        return this.removeById(id);
    }

    @Override
    public UserVO getUserById(Long id) {
        User user = this.getById(id);
        return toVO(user);
    }

    @Override
    public UserVO getUserDetail(Long id) {
        User user = this.getById(id);
        if (user == null) {
            return null;
        }
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }

    @Override
    public List<UserVO> getUserList() {
        return this.list().stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public IPage<UserVO> getUserPage(UserQueryDTO dto) {
        Page<User> page = new Page<>(dto.getCurrent(), dto.getSize());
        IPage<User> userPage = this.lambdaQuery()
                .like(dto.getName() != null, User::getName, dto.getName())
                .ge(dto.getMinAge() != null, User::getAge, dto.getMinAge())
                .le(dto.getMaxAge() != null, User::getAge, dto.getMaxAge())
                .like(dto.getEmail() != null, User::getEmail, dto.getEmail())
                .page(page);
        return userPage.convert(this::toVO);
    }

    private UserVO toVO(User user) {
        if (user == null) {
            return null;
        }
        UserVO vo = new UserVO();
        BeanUtils.copyProperties(user, vo);
        return vo;
    }

    @Override
    public long countByAgeRange(
            Integer minAge,
            Integer maxAge) {

        return this.lambdaQuery()
                .ge(minAge != null, User::getAge, minAge)
                .le(maxAge != null, User::getAge, maxAge)
                .count();
    }

}