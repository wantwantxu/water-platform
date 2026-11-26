package com.bixww.forecast.eval.dto;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 评价请求 DTO
 * 支持：
 * - 提交预测与观测文件（前端可上传并返回文件路径）
 * - 或传入模型 id 和时间段，由后台从 DB 读取预报与观测
 */
@Data
public class EvalRequestDTO {
    private Long modelId;
    private String evalName;
    private Double threshold;         // 事件阈值，null 表示不做事件检测
    private String leadTimes;         // "1,3,6" 逗号分隔，单位小时
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String obsFilePath;       // 上传的观测 CSV 路径
    private String fcstFilePath;      // 上传的预报 CSV 路径
    private String runBy;
}
