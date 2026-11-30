package com.bixww.xcommon.handler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.*;
import java.time.LocalDateTime;

/**
 * 只作用于「MyBatis ↔ 数据库」这一层
 * 数据库 (timestamp)
 *    ⇄
 * JDBC (Timestamp)
 *    ⇄
 * MyBatis TypeHandler
 *    ⇄
 * Java 实体类 LocalDateTime
 *
 * PostgreSQL / MySQL 存的是 timestamp
 * Java 用的是 LocalDateTime
 * JDBC 默认转换在某些环境下：
 * 时区错
 * 类型不兼容
 * 报错
 * 这个 TypeHandler 做了“强制、明确的双向转换”
 */
public class LocalDateTimeTypeHandler extends BaseTypeHandler<LocalDateTime> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, LocalDateTime parameter, JdbcType jdbcType) throws SQLException {
        ps.setTimestamp(i, Timestamp.valueOf(parameter));
    }

    @Override
    public LocalDateTime getNullableResult(ResultSet rs, String columnName) throws SQLException {
        Timestamp ts = rs.getTimestamp(columnName);
        return ts != null ? ts.toLocalDateTime() : null;
    }

    @Override
    public LocalDateTime getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        Timestamp ts = rs.getTimestamp(columnIndex);
        return ts != null ? ts.toLocalDateTime() : null;
    }

    @Override
    public LocalDateTime getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        Timestamp ts = cs.getTimestamp(columnIndex);
        return ts != null ? ts.toLocalDateTime() : null;
    }
}
