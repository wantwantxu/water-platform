package com.bixww.xcommon.exception;

import com.bixww.common.exception.ErrorCode;
import com.bixww.common.exception.enums.GlobalErrorCodeConstants;

/**
 * 业务逻辑异常
 */
public final class ServiceException extends RuntimeException {

    /**
     * 业务错误码
     */
    private Integer code;

    public ServiceException(String message) {
        super(message);
        this.code = GlobalErrorCodeConstants.INTERNAL_SERVER_ERROR.getCode();  // 关键：设置默认 code
    }

    public ServiceException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.code = errorCode.getCode();
    }

    public ServiceException(ErrorCode errorCode, String detailMessage) {
        super(errorCode.getMessage() + (detailMessage != null ? "：" + detailMessage : ""));
        this.code = errorCode.getCode();
    }

    public ServiceException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public ServiceException(Integer code, String message, String detailMessage) {
        super(message + (detailMessage != null ? "：" + detailMessage : ""));
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}