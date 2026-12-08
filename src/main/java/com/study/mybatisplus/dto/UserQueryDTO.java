package com.study.mybatisplus.dto;

import lombok.Data;

@Data
public class UserQueryDTO {
private Long current =1L;
private Long size =10L;
private String name;
private Integer minAge;
private Integer maxAge;
private String email;
}
