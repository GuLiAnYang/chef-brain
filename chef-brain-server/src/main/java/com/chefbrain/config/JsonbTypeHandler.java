package com.chefbrain.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

/**
 * MyBatis TypeHandler for Map/Object <-> JSONB (PostgreSQL)
 * (V2 - 修正版, 不依赖 PGobject)
 * @author Anyang
 */
@MappedTypes(Object.class)
@MappedJdbcTypes(JdbcType.OTHER)
public class JsonbTypeHandler extends BaseTypeHandler<Object> {

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, Object parameter, JdbcType jdbcType) throws SQLException {
        try {
            // 1. 将 Java Map 转换为 JSON 字符串
            String jsonString = objectMapper.writeValueAsString(parameter);

            // 2. (核心) 直接使用 setString，并指定 SQL 类型为 OTHER
            // PostgreSQL JDBC 驱动会将其正确处理为 jsonb
            ps.setObject(i, jsonString, Types.OTHER);

        } catch (Exception e) {
            throw new SQLException("Error serializing JSON object", e);
        }
    }

    @Override
    public Object getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String json = rs.getString(columnName);
        return parseJson(json);
    }

    @Override
    public Object getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String json = rs.getString(columnIndex);
        return parseJson(json);
    }

    @Override
    public Object getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String json = cs.getString(columnIndex);
        return parseJson(json);
    }

    private Object parseJson(String json) throws SQLException {
        if (json == null || json.isEmpty()) {
            return null;
        }
        try {
            // 3. 将 JSON 字符串转回 Java Map
            return objectMapper.readValue(json, Object.class);
        } catch (Exception e) {
            throw new SQLException("Error parsing JSON object", e);
        }
    }
}
