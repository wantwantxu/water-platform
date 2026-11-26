package com.bixww.utils;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.bixww.duty.dto.NotifyResponseDTO;

/**
 * 基于Hutool的HTTP JSON请求工具类
 */
public class HutoolHttpJsonUtil {

    /**
     * 发送POST请求（JSON参数）
     *
     * @param url     请求地址
     * @param jsonStr JSON字符串参数
     * @return 响应结果（包含是否成功、状态码、响应体）
     */
    public static NotifyResponseDTO sendNotify(String url, String jsonStr) {
        // 1. 发送POST请求
        HttpResponse response = HttpRequest.post(url)
                .header("Content-Type", "application/json") // 设置请求头为JSON
                .body(jsonStr) // 设置请求体
                .timeout(10000) // 超时时间10秒
                .execute();

        // 2. 获取响应状态码和响应体
        int statusCode = response.getStatus();
        String body = response.body();
        // 3. 判断是否成功（默认2xx状态码为成功）
        boolean success = isHttpSuccess(statusCode);
        return new NotifyResponseDTO(success, statusCode, body);
    }

    /**
     * 判断响应是否成功（2xx状态码为成功）
     */
    public static boolean isHttpSuccess(int statusCode) {
        return statusCode >= 200 && statusCode < 300;
    }


    // ==================== 使用示例 ====================
    public static void main(String[] args) {
        String url = "https://example.com/api";
        String jsonParam = "{\"key\":\"value\"}"; // 替换为你的JSON参数

        NotifyResponseDTO result = sendNotify(url, jsonParam);
        System.out.println("请求结果: " + result);
    }
}