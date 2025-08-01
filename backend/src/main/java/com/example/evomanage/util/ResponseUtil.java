// com/example/evomanage/util/ResponseUtil.java
package com.example.evomanage.util;

import org.springframework.http.ResponseEntity;

/**
 * ResponseEntity 工具类，统一封装返回值
 */
public class ResponseUtil {

    public static <T> ResponseEntity<ApiResponse<T>> ok(T data) {
        return ResponseEntity.ok(ApiResponse.success(data));
    }

    public static <T> ResponseEntity<ApiResponse<T>> ok(String message, T data) {
        return ResponseEntity.ok(ApiResponse.success(message, data));
    }

    public static <T> ResponseEntity<ApiResponse<T>> error(String message) {
        return ResponseEntity.ok(ApiResponse.fail(message));
    }

    public static <T> ResponseEntity<ApiResponse<T>> error(Integer code, String message) {
        return ResponseEntity.ok(ApiResponse.fail(code, message));
    }
}
