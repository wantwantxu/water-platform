package com.bixww.xcommon.handler;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class StringToTimestampTypeHandler extends BaseTypeHandler<String> {
    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, String parameter, JdbcType jdbcType) throws SQLException {
        try {
            if(parameter.matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}")) {
                LocalDateTime localDateTime = LocalDateTime.parse(parameter, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
                ps.setTimestamp(i, Timestamp.valueOf(localDateTime));
            } else {
                ps.setString(i, parameter);
                // 字符串格式不匹配，不进行日期转换操作
                // 可以选择抛出异常或执行其他逻辑
            }
        } catch (DateTimeParseException e) {
            // handle parse exception
        }
    }

    @Override
    public String getNullableResult(ResultSet resultSet, String columnName) throws SQLException {
        // 从结果集中获取指定列的原始数据
        return resultSet.getString(columnName);
    }

    @Override
    public String getNullableResult(ResultSet resultSet, int i) throws SQLException {
        return null;
    }

    @Override
    public String getNullableResult(CallableStatement callableStatement, int i) throws SQLException {
        return null;
    }

//    @Override
//    public String getNullableResult(ResultSet rs, String columnName) throws SQLException {
//        Timestamp timestamp = rs.getTimestamp(columnName);
//        if (timestamp != null) {
//            return sdf.format(timestamp);
//        }
//        return null;
//    }
//
//    @Override
//    public String getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
//        Timestamp timestamp = rs.getTimestamp(columnIndex);
//        if (timestamp != null) {
//            return sdf.format(timestamp);
//        }
//        return null;
//    }
//
//    @Override
//    public String getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
//        Timestamp timestamp = cs.getTimestamp(columnIndex);
//        if (timestamp != null) {
//            return sdf.format(timestamp);
//        }
//        return null;
//    }
}
