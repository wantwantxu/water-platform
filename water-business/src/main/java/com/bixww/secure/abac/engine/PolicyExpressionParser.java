package com.bixww.secure.abac.engine;

import com.bixww.secure.abac.model.PolicyExpression;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * 策略表达式解析器
 *
 * 支持的语法：
 *   *                                       → 通配符（全部站点）
 *   type:RR                                 → 单条件
 *   basin_code:CHANGJIANG AND type:RR       → AND 组合（优先级高于 OR）
 *   region_code:420000 OR region_code:510000 → OR 组合
 *   basin_code:CHANGJIANG AND type:RR OR region_code:420000 → AND 优先于 OR
 */
public class PolicyExpressionParser {

    private static final Logger log = LoggerFactory.getLogger(PolicyExpressionParser.class);

    /**
     * 解析策略表达式字符串为 AST
     *
     * @param expression 表达式字符串，如 "basin_code:CHANGJIANG AND type:RR"
     * @return 解析后的 PolicyExpression AST
     */
    public static PolicyExpression parse(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            return PolicyExpression.wildcard();
        }

        String trimmed = expression.trim();

        // 通配符
        if (PolicyExpression.WILDCARD.equals(trimmed)) {
            return PolicyExpression.wildcard();
        }

        try {
            // 分词
            List<Token> tokens = tokenize(trimmed);
            // 递归下降解析（AND 优先于 OR）
            PolicyExpression result = parseOrExpression(tokens, new int[]{0});
            result.setRawExpression(trimmed);
            return result;
        } catch (Exception e) {
            log.error("策略表达式解析失败: {}", expression, e);
            return PolicyExpression.wildcard();
        }
    }

    // ---- 词法分析 ----

    private enum TokenType {
        CONDITION,  // attribute:value
        AND,        // AND
        OR          // OR
    }

    private static class Token {
        TokenType type;
        String attribute;
        String value;

        Token(TokenType type, String attribute, String value) {
            this.type = type;
            this.attribute = attribute;
            this.value = value;
        }
    }

    /**
     * 将表达式字符串分词
     */
    private static List<Token> tokenize(String expression) {
        List<Token> tokens = new ArrayList<>();
        String[] parts = expression.split("\\s+");

        for (String part : parts) {
            String upper = part.toUpperCase();
            if ("AND".equals(upper)) {
                tokens.add(new Token(TokenType.AND, null, null));
            } else if ("OR".equals(upper)) {
                tokens.add(new Token(TokenType.OR, null, null));
            } else {
                // 同时支持冒号(:)和等号(=)作为属性值分隔符
                // ExpressionBuilder.vue 生成 = 号；旧数据/文档用 : 号
                int sepIndex = -1;
                char sepChar = 0;
                for (int i = 0; i < part.length(); i++) {
                    char c = part.charAt(i);
                    if (c == ':' || c == '=') {
                        sepIndex = i;
                        sepChar = c;
                        break;
                    }
                }
                if (sepIndex > 0) {
                    String attr = part.substring(0, sepIndex).trim();
                    String val = part.substring(sepIndex + 1).trim();
                    tokens.add(new Token(TokenType.CONDITION, attr, val));
                } else {
                    log.warn("无法识别的表达式片段: {}", part);
                }
            }
        }

        return tokens;
    }

    // ---- 递归下降语法分析（AND 优先于 OR）----

    /**
     * 解析 OR 表达式: andExpr (OR andExpr)*
     */
    private static PolicyExpression parseOrExpression(List<Token> tokens, int[] pos) {
        PolicyExpression left = parseAndExpression(tokens, pos);

        while (pos[0] < tokens.size() && tokens.get(pos[0]).type == TokenType.OR) {
            pos[0]++; // 跳过 OR
            PolicyExpression right = parseAndExpression(tokens, pos);
            List<PolicyExpression> children = new ArrayList<>();

            // 如果左边也是 OR，展平子节点
            if (left.getType() == PolicyExpression.ExpressionType.OR) {
                children.addAll(left.getChildren());
            } else {
                children.add(left);
            }
            children.add(right);

            left = PolicyExpression.or(children);
        }

        return left;
    }

    /**
     * 解析 AND 表达式: condition (AND condition)*
     */
    private static PolicyExpression parseAndExpression(List<Token> tokens, int[] pos) {
        PolicyExpression left = parseCondition(tokens, pos);

        while (pos[0] < tokens.size() && tokens.get(pos[0]).type == TokenType.AND) {
            pos[0]++; // 跳过 AND
            PolicyExpression right = parseCondition(tokens, pos);
            List<PolicyExpression> children = new ArrayList<>();

            // 如果左边也是 AND，展平子节点
            if (left.getType() == PolicyExpression.ExpressionType.AND) {
                children.addAll(left.getChildren());
            } else {
                children.add(left);
            }
            children.add(right);

            left = PolicyExpression.and(children);
        }

        return left;
    }

    /**
     * 解析单条件
     */
    private static PolicyExpression parseCondition(List<Token> tokens, int[] pos) {
        if (pos[0] >= tokens.size()) {
            return PolicyExpression.wildcard();
        }

        Token token = tokens.get(pos[0]);
        pos[0]++;

        if (token.type == TokenType.CONDITION) {
            return PolicyExpression.condition(token.attribute, token.value);
        }

        log.warn("期望条件表达式，但遇到: {}", token.type);
        return PolicyExpression.wildcard();
    }
}
