package com.study.mybatisplus.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.BlockAttackInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MybatisPlusConfig {

    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {

        // 1. 创建 MyBatis-Plus 插件管理器
        MybatisPlusInterceptor interceptor =
                new MybatisPlusInterceptor();

        // 2. 防止全表更新和删除
        interceptor.addInnerInterceptor(
                new BlockAttackInnerInterceptor()
        );

        // 3. 创建 MySQL 分页插件
        PaginationInnerInterceptor pagination =
                new PaginationInnerInterceptor(DbType.MYSQL);

        // 4. 限制每页最多查询100条
        pagination.setMaxLimit(100L);

        // 5. 超出总页数时不自动返回第一页
        pagination.setOverflow(false);

        // 6. 添加分页插件
        interceptor.addInnerInterceptor(pagination);

        return interceptor;
    }
}