package com.bixww.notify.api.v1.dto;

import java.util.ArrayList;
import java.util.List;

public class NotifyResult {
    private boolean success;
    private String message;          // 总体结果说明
    private String taskId;           // 任务唯一ID
    private long timestamp;

    private List<String> failedTargets; // 失败的用户
    private List<String> successTargets; // 成功的用户
    /** 实际发送成功的渠道编码，如 VOICE_CALL、SMS */
    private List<String> successChannels;

    public NotifyResult() {
        this.failedTargets = new ArrayList<>();
        this.successTargets = new ArrayList<>();
        this.successChannels = new ArrayList<>();
    }

    public NotifyResult(boolean success, String message, String taskId, long timestamp) {
        this.success = success;
        this.message = message;
        this.taskId = taskId;
        this.timestamp = timestamp;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public List<String> getFailedTargets() {
        return failedTargets;
    }

    public void setFailedTargets(List<String> failedTargets) {
        this.failedTargets = failedTargets;
    }

    public List<String> getSuccessTargets() {
        return successTargets;
    }

    public void setSuccessTargets(List<String> successTargets) {
        this.successTargets = successTargets;
    }

    public List<String> getSuccessChannels() {
        return successChannels;
    }

    public void setSuccessChannels(List<String> successChannels) {
        this.successChannels = successChannels;
    }
}
