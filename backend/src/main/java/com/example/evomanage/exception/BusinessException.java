package com.example.evomanage.exception;

import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final Integer code;
    private final String message;
    private final Integer httpStatus; // 对应的HTTP状态码

    public BusinessException(Integer code, String message) {
        this(code, message, 500); // 默认为 500 INTERNAL_SERVER_ERROR
    }

    public BusinessException(Integer code, String message, Integer httpStatus) {
        super(message);
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    // 可以定义一些常见的业务错误，方便使用
    public static BusinessException userNotFound() {
        return new BusinessException(1001, "用户不存在", 404);
    }

    public static BusinessException loginFailed() {
        return new BusinessException(1002, "用户名或密码错误", 401); // 401 Unauthorized
    }
    
    public static BusinessException unauthorizedAccess() {
        return new BusinessException(1003, "无权限访问", 403); // 403 Forbidden
    }

    // ... 可以根据业务需要添加更多特定异常
} 