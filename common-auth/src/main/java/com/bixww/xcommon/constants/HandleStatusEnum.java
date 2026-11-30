package com.bixww.xcommon.constants;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 处置状态枚举（全业务流程状态）
 * Handling status enum (full business process status)
 */
public enum HandleStatusEnum {

    /**
     * 发送中 - 消息正在发送过程中
     */
    SENDING("send", "发送中", "消息正在发送过程中", false),

    /**
     * 已发送 - 消息已成功发送到目标
     */
    SENT("sent", "已发送", "消息已成功发送到目标", false),

    /**
     * 发送失败 - 消息发送失败
     */
    FAILED("fail", "发送失败", "消息发送失败", true),

    /**
     * 已接收 - 接收方已确认收到消息
     */
    RECEIVED("recv", "已接收", "接收方已确认收到消息", false),

    /**
     * 已读 - 接收方已阅读消息
     */
    READ("read", "已读", "接收方已阅读消息", true),

    /**
     * 已处理 - 接收方已处理消息
     */
    PROCESSED("proc", "已处理", "接收方已处理消息", true),

    /**
     * 已取消 - 消息发送已被取消
     */
    CANCELLED("CANC", "已取消", "消息发送已被取消", true),
    /* ========== 基础状态 ========== */
    PENDING("pending", "待处理", "初始等待处理状态", false),
    CONFIRMED("confirmed", "已确认", "问题已确认存在", false),
    ASSIGNED("assigned", "已分配", "任务已分配给处理人员", false),

    /* ========== 处理过程状态 ========== */
    PROCESSING("processing", "处理中", "处理人员正在处理", false),
    UNDER_REPAIR("under_repair", "维修中", "设备正在维修维护", false),
    TRANSFERRED("transferred", "已转派", "已转给其他人员处理", false),
    NEED_CONFIRM("need_confirm", "需确认", "需要相关人员确认", false),

    /* ========== 通知相关状态 ========== */
    NOTIFIED("notified", "已通知", "相关方已收到通知", true),
    UNNOTIFIED("unnotified", "未通知", "尚未发送通知", false),

    /* ========== 维修结果状态 ========== */
    REPAIRED("repaired", "已修复", "设备已完成修复", true),
    MALFUNCTION("malfunction", "故障", "设备发生故障", false),
    REPAIR_REQUESTED("repair_requested", "报修", "已提交维修申请", false),
    WAITING_ACCEPTANCE("waiting_acceptance", "待验收", "等待维修结果验收", false),

    /* ========== 终态 ========== */
    COMPLETED("completed", "已完成", "处理流程全部完成", true),
    RESOLVED("resolved", "已解决", "问题已解决", true),
    CLOSED("closed", "已关闭", "工单已正式关闭", true),
    REJECTED("rejected", "已驳回", "无效告警或工单被驳回", true),
    SCRAPPED("scrapped", "报废", "设备已报废处理", true),

    /* ========== 异常状态 ========== */
    TIMEOUT("timeout", "已超时", "未在规定时间内处理", false),
    SUSPENDED("suspended", "已暂停", "处理被暂时中止", false);

    private final String code;
    private final String name;
    private final String description;
    private final boolean isStableState; // 是否为稳定状态（无需后续操作）

    private static final Map<String, HandleStatusEnum> CODE_MAP = Arrays.stream(values())
            .collect(Collectors.toMap(HandleStatusEnum::getCode, status -> status));

    HandleStatusEnum(String code, String name, String description, boolean isStableState) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.isStableState = isStableState;
    }

    /* ========== 核心方法 ========== */
    public static HandleStatusEnum fromCode(String code) {
        return CODE_MAP.getOrDefault(code, PENDING);
    }

    /**
     * 是否为终态（不可再变更的状态）
     */
    public boolean isFinalState() {
        return this == CLOSED ||
                this == REJECTED ||
                this == SCRAPPED;
    }

    /**
     * 是否为可重新打开的状态
     */
    public boolean canReopen() {
        return this == CLOSED ||
                this == REJECTED ||
                this == COMPLETED ||
                this == RESOLVED;
    }

    /**
     * 获取所有需要人工干预的状态
     */
    public static List<HandleStatusEnum> getManualActionRequiredStates() {
        return Arrays.asList(
                NEED_CONFIRM,
                WAITING_ACCEPTANCE,
                UNNOTIFIED,
                TIMEOUT
        );
    }

    /* ========== 状态流转校验 ========== */
    /**
     * 检查状态是否允许转换到目标状态
     * @param target 目标状态
     */
    public boolean canTransferTo(HandleStatusEnum target) {
        // 终态不可变更
        if (this.isFinalState()) return false;

        // 特殊流转规则
        if (this == REPAIRED && target == WAITING_ACCEPTANCE) return true;
        if (this == WAITING_ACCEPTANCE && target == COMPLETED) return true;

        // JDK 8兼容的switch语句
        switch (target) {
            case NOTIFIED:
                return !this.isStableState;
            case REPAIRED:
                return this == UNDER_REPAIR || this == MALFUNCTION;
            case RESOLVED:
                return !this.isStableState && this != REPAIR_REQUESTED;
            default:
                return !target.isFinalState() || this.isStableState;
        }
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public boolean isStableState() {
        return isStableState;
    }
}