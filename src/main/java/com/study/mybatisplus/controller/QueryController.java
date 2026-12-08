package com.study.mybatisplus.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.study.mybatisplus.entity.User;
import com.study.mybatisplus.mapper.UserMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;

import java.util.List;

@RestController
@RequestMapping("/api/query")
public class QueryController {

    private final UserMapper userMapper;

    public QueryController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @GetMapping("/name")
    public List<User> queryByName(@RequestParam("name") String name) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("name", name);
        return userMapper.selectList(wrapper);
    }

    @GetMapping("/search")
    public List<User> search(@RequestParam("keyword") String keyword) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.like("name", keyword);
        return userMapper.selectList(wrapper);
    }

    @GetMapping("/age")
    public List<User> queryByAge(
            @RequestParam("minAge") Integer minAge,
            @RequestParam("maxAge") Integer maxAge) {

        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.between("age", minAge, maxAge);
        return userMapper.selectList(wrapper);
    }

    @GetMapping("/sort")
    public List<User> sort() {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("age");
        return userMapper.selectList(wrapper);
    }

    @GetMapping("/filter")
    public List<User> filter(
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "minAge", required = false) Integer minAge,
            @RequestParam(value = "maxAge", required = false) String maxAge,
            @RequestParam(value = "email", required = false) String email) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.like(
                name != null && !name.isBlank(),
                "name",
                name);
        wrapper.ge(minAge != null, "age", minAge);
        wrapper.le(maxAge != null, "age", maxAge);
        wrapper.like(email != null && !email.isBlank(), "email", email);
        wrapper.orderByDesc("age");
        return userMapper.selectList(wrapper);
    }

    // 根据姓名模糊查询用户
    @GetMapping("/lambda/search")
    public List<User> lambdaSearch(@RequestParam("name") String name) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(User::getName, name);
        return userMapper.selectList(wrapper);
    }

    @GetMapping("/lambda/filter")
    public List<User> lambdaFilter(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer minAge,
            @RequestParam(required = false) Integer maxAge,
            @RequestParam(required = false) String email) {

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

        return userMapper.selectList(wrapper);
    }

    @PutMapping("/lambda/update")
    public int lambdaUpdate(
            @RequestParam("id") Long id,
            @RequestParam(value = "name", required = false) String name,
            @RequestParam(value = "age", required = false) Integer age,
            @RequestParam(value = "email", required = false) String email) {

        boolean hasName = name != null && !name.isBlank();
        boolean hasAge = age != null;
        boolean hasEmail = email != null && !email.isBlank();

        // 防止没有需要修改的字段
        if (!hasName && !hasAge && !hasEmail) {
            return 0;
        }

        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<>();

        wrapper
                .eq(User::getId, id)
                .set(hasName, User::getName, name)
                .set(hasAge, User::getAge, age)
                .set(hasEmail, User::getEmail, email);

        return userMapper.update(null, wrapper);
    }

    @PutMapping("/lambda/batchUpdate")
    public int batchUpdate() {

        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<>();

        wrapper
                .lt(User::getAge, 18)
                .set(User::getAge, 18);

        return userMapper.update(null, wrapper);
    }
}