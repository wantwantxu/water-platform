package com.bixww.duty.dto;

/**
 * 通知模板需要的关键参数
 */
public class NotifyResponseDTO {

    private final boolean success;  // 是否成功
    private final int statusCode;   // HTTP状态码
    private final String body;      // 响应体

    public NotifyResponseDTO(boolean success, int statusCode, String body) {
        this.success = success;
        this.statusCode = statusCode;
        this.body = body;
    }


    @Override
    public String toString() {
        return "JsonResponse{" +
                "success=" + success +
                ", statusCode=" + statusCode +
                ", body='" + body + '\'' +
                '}';
    }

    public boolean isSuccess() {
        return success;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getBody() {
        return body;
    }
}
