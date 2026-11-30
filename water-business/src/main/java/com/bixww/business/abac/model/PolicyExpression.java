package com.bixww.business.abac.model;

import java.util.List;

/**
 * 策略表达式 AST（抽象语法树）
 *
 * 支持的表达式语法：
 *   *                                       → 全部站点（超级管理员）
 *   type:RR                                 → 单条件
 *   basin_code:CHANGJIANG AND type:RR       → AND 组合
 *   region_code:420000 OR region_code:510000 → OR 组合
 */
public class PolicyExpression {

    /** 通配符，匹配全部站点 */
    public static final String WILDCARD = "*";

    /** 表达式类型 */
    public enum ExpressionType {
        /** 通配符 *，匹配全部 */
        WILDCARD,
        /** 单条件: attribute:value */
        CONDITION,
        /** AND 组合 */
        AND,
        /** OR 组合 */
        OR
    }

    private ExpressionType type;

    /** 单条件的属性名 */
    private String attribute;

    /** 单条件的属性值 */
    private String value;

    /** AND/OR 的子表达式列表 */
    private List<PolicyExpression> children;

    /** 原始表达式字符串 */
    private String rawExpression;

    // ---- 工厂方法 ----

    /**
     * 创建通配符表达式
     */
    public static PolicyExpression wildcard() {
        PolicyExpression expr = new PolicyExpression();
        expr.type = ExpressionType.WILDCARD;
        expr.rawExpression = WILDCARD;
        return expr;
    }

    /**
     * 创建单条件表达式
     */
    public static PolicyExpression condition(String attribute, String value) {
        PolicyExpression expr = new PolicyExpression();
        expr.type = ExpressionType.CONDITION;
        expr.attribute = attribute;
        expr.value = value;
        expr.rawExpression = attribute + ":" + value;
        return expr;
    }

    /**
     * 创建 AND 组合表达式
     */
    public static PolicyExpression and(List<PolicyExpression> children) {
        PolicyExpression expr = new PolicyExpression();
        expr.type = ExpressionType.AND;
        expr.children = children;
        return expr;
    }

    /**
     * 创建 OR 组合表达式
     */
    public static PolicyExpression or(List<PolicyExpression> children) {
        PolicyExpression expr = new PolicyExpression();
        expr.type = ExpressionType.OR;
        expr.children = children;
        return expr;
    }

    // ---- Getters ----

    public ExpressionType getType() {
        return type;
    }

    public String getAttribute() {
        return attribute;
    }

    public String getValue() {
        return value;
    }

    public List<PolicyExpression> getChildren() {
        return children;
    }

    public String getRawExpression() {
        return rawExpression;
    }

    public void setRawExpression(String rawExpression) {
        this.rawExpression = rawExpression;
    }

    /**
     * 是否通配符（匹配全部站点）
     */
    public boolean isWildcard() {
        return type == ExpressionType.WILDCARD;
    }

    @Override
    public String toString() {
        if (rawExpression != null) {
            return rawExpression;
        }
        switch (type) {
            case WILDCARD:
                return WILDCARD;
            case CONDITION:
                return attribute + ":" + value;
            case AND:
                return String.join(" AND ", children.stream().map(PolicyExpression::toString).toArray(String[]::new));
            case OR:
                return String.join(" OR ", children.stream().map(PolicyExpression::toString).toArray(String[]::new));
            default:
                return "UNKNOWN";
        }
    }
}
