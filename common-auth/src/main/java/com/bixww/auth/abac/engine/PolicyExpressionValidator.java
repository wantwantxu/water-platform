package com.bixww.auth.abac.engine;

/**
 * 策略表达式写入校验接口。
 *
 * common-auth 只定义契约，具体语法校验由业务模块的 ABAC 引擎实现并注册为 Bean；
 * 这样策略服务可以在保存前 fail-fast，而 common-auth 不反向依赖业务模块。
 */
public interface PolicyExpressionValidator {

    /**
     * 校验表达式合法性。
     *
     * @param expression 策略表达式
     * @throws IllegalArgumentException 表达式非法
     */
    void validate(String expression);
}
