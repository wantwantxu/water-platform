package com.bixww.xcommon.vo;

import com.bixww.xcommon.exception.GlobalException;
import com.bixww.xcommon.exception.enums.GlobalErrorCodeConstants;

/**
 * 通用返回对象
 *
 * @param <T> 业务数据类型
 */
public class CommonResult<T> implements java.io.Serializable {

    private static final long serialVersionUID = 1L;

    private long code;
    private String message;
    private T result;

    protected CommonResult() {
    }

    protected CommonResult(long code, String message) {
        this.code = code;
        this.message = message;
    }

    protected CommonResult(long code, String message, T result) {
        this.code = code;
        this.message = message;
        this.result = result;
    }

    public static <T> CommonResult<T> unauthorized(String message) {
        return new CommonResult<>(GlobalErrorCodeConstants.UNAUTHORIZED.getCode(), message);
    }

    public static <T> CommonResult<T> forbidden(String message) {
        return new CommonResult<>(GlobalErrorCodeConstants.FORBIDDEN.getCode(), message);
    }

    public static <T> CommonResult<T> success() {
        return new CommonResult<>(GlobalErrorCodeConstants.SUCCESS.getCode(),
                GlobalErrorCodeConstants.SUCCESS.getMessage());
    }

    public static <T> CommonResult<T> success(T data) {
        return success(data, GlobalErrorCodeConstants.SUCCESS.getMessage());
    }

    public static <T> CommonResult<T> success(T data, String message) {
        return new CommonResult<>(GlobalErrorCodeConstants.SUCCESS.getCode(), message, data);
    }

    public static <T> CommonResult<T> failed() {
        return new CommonResult<>(GlobalErrorCodeConstants.INTERNAL_SERVER_ERROR.getCode(),
                GlobalErrorCodeConstants.INTERNAL_SERVER_ERROR.getMessage());
    }

    public static <T> CommonResult<T> failed(Integer errorCode, String message) {
        return new CommonResult<>(errorCode, message, null);
    }

    public static <T> CommonResult<T> failed(Integer errorCode, String message, String detailMessage) {
        return new CommonResult<>(errorCode, message, null);
    }

    public static <T> CommonResult<T> failed(String message) {
        return new CommonResult<>(GlobalErrorCodeConstants.INTERNAL_SERVER_ERROR.getCode(), message, null);
    }

    public static <T> CommonResult<T> failed(GlobalException globalException) {
        return failed(globalException.getCode(), globalException.getMessage(), globalException.getDetailMessage());
    }

    public long getCode() {
        return code;
    }

    public void setCode(long code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getResult() {
        return result;
    }

    public void setResult(T result) {
        this.result = result;
    }
}
