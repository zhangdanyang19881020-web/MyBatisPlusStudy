package com.study.mybatisplus.exception;

import com.study.mybatisplus.common.Result;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import com.study.mybatisplus.common.Result;
import com.study.mybatisplus.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.ResponseEntity;


@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    //1.处理自定义业务异常
  @ExceptionHandler(BusinessException.class)
  public ResponseEntity<Result<Void>>
    handleBusinessException(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        int status=e.getCode();

        //防止使用不合法的HTTP错误状态码
        if(status<400 || status>=599){
            status=400;
        }

        return ResponseEntity.status(status)
        .body(Result.error(status, e.getMessage()));
    }

    //2.处理非法参数异常
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Result<Void>>
    handleIllegalArgumentException(IllegalArgumentException e) {
        log.warn("非法参数异常: {}", e.getMessage());

        return ResponseEntity.badRequest().body(Result.error(400, e.getMessage()));
    }

    //处理Spring HTTP状态异常
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Result<Void>>
    handleResponseStatusException(ResponseStatusException e) {
        log.warn("HTTP状态异常: {}", e.getMessage());
        return ResponseEntity.status(e.getStatusCode().value())
        .body(Result.error(e.getStatusCode().value(), e.getMessage()));
    }

    //处理其他异常
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>>
    handleException(Exception e) {
        log.error("未知异常: {}", e.getMessage());
        return ResponseEntity.internalServerError().body(Result.error(500, "服务器内部错误"));
    }
}