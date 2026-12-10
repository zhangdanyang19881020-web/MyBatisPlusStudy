package com.study.mybatisplus.controller;

import com.study.mybatisplus.mapper.UserMapper;
import com.study.mybatisplus.service.UserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import java.util.List;
import com.study.mybatisplus.entity.User;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import com.study.mybatisplus.common.Result;
import com.study.mybatisplus.vo.UserVO;

@RestController
@RequestMapping("/api/user")
public class UserController {

    private final UserMapper userMapper;
    private final UserService userService;

    public UserController(UserMapper userMapper, UserService userService) {
        this.userMapper = userMapper;
        this.userService = userService;
    }

    @GetMapping("/service/list")
    public List<User> serviceList() {
        return userService.list();
    }

    @GetMapping("/service/adults")
    public List<User> getAdults() {

        return userService.lambdaQuery()
                .ge(User::getAge, 18)
                .orderByDesc(User::getId)
                .list();
    }

    @GetMapping("/service/page")
    public IPage<User> servicePage(
            @RequestParam(value = "current", defaultValue = "1") Long current,

            @RequestParam(value = "size", defaultValue = "10") Long size,

            @RequestParam(value = "name", required = false) String name) {

        if (current < 1 || size < 1 || size > 100) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "分页参数不合法");
        }

        Page<User> page = new Page<>(current, size);

        return userService.lambdaQuery()
                .like(
                        name != null && !name.isBlank(),
                        User::getName,
                        name)
                .orderByDesc(User::getId)
                .page(page);
    }

    @GetMapping("/service/countByAge")
    public long countByAge(
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge) {

        return userService.countByAgeRange(
                minAge,
                maxAge);
    }

    @PostMapping("/service/save")
    public Result<String> serviceSave(@RequestBody User user) {
        boolean success = userService.save(user);
        if (success) {
            return Result.success("创建用户成功");
        } else {
            return Result.error("创建用户失败");
        }
    }

    @GetMapping("/service/detail")
    public Result<UserVO> serviceDetail(@RequestParam Long id) {
        UserVO user = userService.getUserById(id);

        if (user == null) {
            return Result.error(404, "用户不存在");
        }
        return Result.success(user);
    }

    @GetMapping("/vo/detail")
    public Result<UserVO> getUserDetail(
            @RequestParam("id") Long id) {

        return Result.success(
                userService.getUserDetail(id));
    }

    // 查询全部用户
    @GetMapping("/list")
    public List<User> list() {
        return userMapper.selectList(null);
    }

    // 根据ID查询用户
    @GetMapping("/{id}")
    public User get(@PathVariable("id") Long id) {
        return userMapper.selectById(id);
    }

    // 查询用户总数
    @GetMapping("/count")
    public Long count() {
        return userMapper.selectCount(null);
    }

    // 新增用户
    @PostMapping("/add")
    public int add(@RequestBody User user) {
        return userMapper.insert(user);
    }

    // 根据ID修改用户
    @PutMapping("/update")
    public int update(@RequestBody User user) {
        return userMapper.updateById(user);
    }

    // 根据ID删除用户
    @DeleteMapping("/delete/{id}")
    public int delete(@PathVariable("id") Long id) {
        return userMapper.deleteById(id);
    }

    @GetMapping("/page")
    public IPage<User> getPage(
            @RequestParam(value = "current", defaultValue = "1") Long current,
            @RequestParam(value = "size", defaultValue = "10") Long size) {

        // 校验分页参数
        if (current < 1 || size < 1 || size > 100) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "分页参数不合法");
        }

        // 创建分页对象
        Page<User> page = new Page<>(current, size);

        // 设置排序条件
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        wrapper.orderByAsc(User::getId);

        // 执行分页查询
        return userMapper.selectPage(page, wrapper);
    }

    @GetMapping("/page/search")
    public IPage<User> searchPage(
            @RequestParam(value = "current", defaultValue = "1") Long current,
            @RequestParam(value = "size", defaultValue = "10") Long size,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "minAge", required = false) Integer minAge,
            @RequestParam(value = "maxAge", required = false) Integer maxAge,
            @RequestParam(value = "email", required = false) String email) {

        if (current < 1 || size < 1 || size > 100) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "分页参数不合法");
        }

        Page<User> page = new Page<>(current, size);

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        wrapper
                .like(
                        name != null && !name.isBlank(),
                        User::getName,
                        name)
                .ge(
                        minAge != null,
                        User::getAge,
                        minAge)
                .le(
                        maxAge != null,
                        User::getAge,
                        maxAge)
                .like(
                        email != null && !email.isBlank(),
                        User::getEmail,
                        email)
                .orderByDesc(User::getId);

        return userMapper.selectPage(page, wrapper);
    }

}