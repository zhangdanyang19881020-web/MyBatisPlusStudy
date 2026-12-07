package com.study.mybatisplus.controller;

import com.study.mybatisplus.mapper.UserMapper;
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

@RestController
@RequestMapping("/api/user")
public class UserController {
 
    private final UserMapper userMapper;

    public UserController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    //查询全部用户
    @GetMapping("/list")
    public List<User> list() {
        return userMapper.selectList(null);
    }

    //根据ID查询用户
    @GetMapping("/{id}")
    public User get(@PathVariable("id") Long id) {
        return userMapper.selectById(id);
    }

    //查询用户总数
    @GetMapping("/count")
    public Long count() {
        return userMapper.selectCount(null);
    }

    //新增用户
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
    
    
}