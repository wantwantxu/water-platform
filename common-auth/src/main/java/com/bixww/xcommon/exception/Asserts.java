package com.bixww.xcommon.exception;

import com.bixww.common.exception.ErrorCode;


/**
 * 断言处理类，用于抛出各种API异常
 */
public class Asserts {
    public static void fail(String message) {
        throw new ServiceException(message);
    }

    public static void fail(ErrorCode errorCode) {
        throw new ServiceException(errorCode);
    }
}
