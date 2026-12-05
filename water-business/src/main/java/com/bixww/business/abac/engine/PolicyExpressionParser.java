package com.bixww.business.abac.engine;

import com.bixww.business.abac.model.PolicyExpression;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/**
 * 策略表达式解析器。
 *
 * 支持的语法：
 *   *                                              → 通配符（全部站点）
 *   type:RR                                        → 单条件
 *   basin_code:CHANGJIANG AND type:RR              → AND 组合（优先级高于 OR）
 *   region_code:420000 OR region_code:510000       → OR 组合
 *   type:RR AND (region_code:420000 OR type:PP)    → 括号分组
 *
 * 同时支持 : 与 = 两种分隔符，兼容历史策略与前端表达式生成器。
 */
public class PolicyExpressionParser {

    private static final Logger log = LoggerFactory.getLogger(PolicyExpressionParser.class);

    private PolicyExpressionParser() {
    }

    public static PolicyExpression parse(String expression) {
        if (expression == null || expression.trim().isEmpty()) {
            throw new IllegalArgumentException("策略表达式不能为空");
        }
        String trimmed = expression.trim();
        if (PolicyExpression.WILDCARD.equals(trimmed)) {
            return PolicyExpression.wildcard();
        }
        try {
            List<Token> tokens = tokenize(trimmed);
            if (tokens.isEmpty()) {
                throw new IllegalArgumentException("策略表达式没有有效条件");
            }
            int[] position = new int[]{0};
            PolicyExpression result = parseOr(tokens, position);
            if (position[0] != tokens.size()) {
                throw new IllegalArgumentException("策略表达式存在未解析内容");
            }
            result.setRawExpression(trimmed);
            return result;
        } catch (IllegalArgumentException e) {
            throw e;
        } catch (Exception e) {
            log.error("策略表达式解析失败: {}", expression, e);
            throw new IllegalArgumentException("策略表达式格式错误", e);
        }
    }

    private enum TokenType {
        CONDITION, AND, OR, LPAREN, RPAREN
    }

    private static final class Token {
        private final TokenType type;
        private final String attribute;
        private final String value;

        private Token(TokenType type, String attribute, String value) {
            this.type = type;
            this.attribute = attribute;
            this.value = value;
        }
    }

    private static List<Token> tokenize(String expression) {
        List<Token> tokens = new ArrayList<>();
        int index = 0;
        while (index < expression.length()) {
            char current = expression.charAt(index);
            if (Character.isWhitespace(current)) {
                index++;
                continue;
            }
            if (current == '(') {
                tokens.add(new Token(TokenType.LPAREN, null, null));
                index++;
                continue;
            }
            if (current == ')') {
                tokens.add(new Token(TokenType.RPAREN, null, null));
                index++;
                continue;
            }
            int start = index;
            while (index < expression.length()
                    && !Character.isWhitespace(expression.charAt(index))
                    && expression.charAt(index) != '('
                    && expression.charAt(index) != ')') {
                index++;
            }
            String part = expression.substring(start, index);
            String upper = part.toUpperCase();
            if ("AND".equals(upper)) {
                tokens.add(new Token(TokenType.AND, null, null));
            } else if ("OR".equals(upper)) {
                tokens.add(new Token(TokenType.OR, null, null));
            } else {
                int sepIndex = -1;
                for (int i = 0; i < part.length(); i++) {
                    char c = part.charAt(i);
                    if (c == ':' || c == '=') {
                        sepIndex = i;
                        break;
                    }
                }
                if (sepIndex <= 0) {
                    throw new IllegalArgumentException("无法识别的表达式片段: " + part);
                }
                String attr = part.substring(0, sepIndex).trim();
                String value = part.substring(sepIndex + 1).trim();
                if (attr.isEmpty() || value.isEmpty()) {
                    throw new IllegalArgumentException("策略条件属性或值不能为空");
                }
                tokens.add(new Token(TokenType.CONDITION, attr, value));
            }
        }
        return tokens;
    }

    /** or := and (OR and)* */
    private static PolicyExpression parseOr(List<Token> tokens, int[] pos) {
        PolicyExpression left = parseAnd(tokens, pos);
        while (pos[0] < tokens.size() && tokens.get(pos[0]).type == TokenType.OR) {
            pos[0]++;
            PolicyExpression right = parseAnd(tokens, pos);
            List<PolicyExpression> children = new ArrayList<>();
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

    /** and := unary (AND unary)* */
    private static PolicyExpression parseAnd(List<Token> tokens, int[] pos) {
        PolicyExpression left = parseUnary(tokens, pos);
        while (pos[0] < tokens.size() && tokens.get(pos[0]).type == TokenType.AND) {
            pos[0]++;
            PolicyExpression right = parseUnary(tokens, pos);
            List<PolicyExpression> children = new ArrayList<>();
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

    /** unary := condition | '(' or ')' */
    private static PolicyExpression parseUnary(List<Token> tokens, int[] pos) {
        if (pos[0] >= tokens.size()) {
            throw new IllegalArgumentException("策略表达式缺少条件");
        }
        Token token = tokens.get(pos[0]);
        if (token.type == TokenType.LPAREN) {
            pos[0]++;
            PolicyExpression inner = parseOr(tokens, pos);
            if (pos[0] >= tokens.size() || tokens.get(pos[0]).type != TokenType.RPAREN) {
                throw new IllegalArgumentException("策略表达式括号不匹配");
            }
            pos[0]++;
            return inner;
        }
        if (token.type == TokenType.CONDITION) {
            pos[0]++;
            return PolicyExpression.condition(token.attribute, token.value);
        }
        throw new IllegalArgumentException("期望条件表达式，但遇到: " + token.type);
    }
}
