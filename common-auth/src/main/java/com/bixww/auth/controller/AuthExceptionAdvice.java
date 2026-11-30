package com.bixww.auth.controller;

import com.bixww.common.vo.CommonResult;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * 鉴权异常 → 正确 HTTP 状态码。
 * <p>方法级 @PreAuthorize(@pms) 抛出的 AccessDeniedException 默认会被通用 ExceptionAdvice
 * 吞成 500「系统异常」。这里以更高优先级、更具体的 @ExceptionHandler 将其映射为 403/401。</p>
 */
@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AuthExceptionAdvice {

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Object> accessDenied(AccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(CommonResult.forbidden(e.getMessage()));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<Object> unauthenticated(AuthenticationException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(CommonResult.unauthorized(e.getMessage()));
    }
}
