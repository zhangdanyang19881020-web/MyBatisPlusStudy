package com.study.mybatisplus.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

  //业务状态码
  private final Integer code;

  //只传如错误信息
  public BusinessException(String message) {
    super(message);
    this.code = 400;
  }

  //传入状态码和错误信息
  public BusinessException(Integer code, String message) {
    super(message);
    this.code = code;
  }
}
