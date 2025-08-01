package com.example.evomanage.handler;

import com.example.evomanage.util.ApiResponse;
import com.example.evomanage.exception.BusinessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // 处理 @Valid 注解参数校验失败
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST) // HTTP 状态码 400
    public ApiResponse<?> handleValidationExceptions(MethodArgumentNotValidException ex) {
        String errorMessage = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .collect(Collectors.joining(", "));
        logger.warn("Parameter validation failed: {}", errorMessage);
        return ApiResponse.fail(HttpStatus.BAD_REQUEST.value(), "参数校验失败: " + errorMessage);
    }

    // 处理 form-data/x-www-form-urlencoded GET请求参数绑定校验失败 (BindException)
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<?> handleBindExceptions(BindException ex) {
        String errorMessage = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));
        logger.warn("Parameter binding failed: {}", errorMessage);
        return ApiResponse.fail(HttpStatus.BAD_REQUEST.value(), "参数绑定失败: " + errorMessage);
    }
    
    // 处理自定义的 BusinessException
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiResponse<?>> handleBusinessException(BusinessException ex) {
        logger.warn("Business exception: Code={}, Message={}, HTTPStatus={}", ex.getCode(), ex.getMessage(), ex.getHttpStatus(), ex);
        return new ResponseEntity<>(ApiResponse.fail(ex.getCode(), ex.getMessage()), HttpStatus.valueOf(ex.getHttpStatus()));
    }

    // 处理其他所有未捕获的异常
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR) // HTTP 状态码 500
    public ApiResponse<?> handleGlobalException(Exception ex) {
        logger.error("An unexpected error occurred: {}", ex.getMessage(), ex);
        return ApiResponse.fail(HttpStatus.INTERNAL_SERVER_ERROR.value(), "服务器内部错误，请稍后再试或联系管理员");
    }
} 