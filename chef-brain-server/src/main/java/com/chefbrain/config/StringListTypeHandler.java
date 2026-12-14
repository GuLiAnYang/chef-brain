package com.chefbrain.config;

import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

import java.sql.Array;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;

/**
 * MyBatis TypeHandler for List<String> <-> text[] (PostgreSQL Array)
 * (核心：处理偏好、禁忌等标签)
 * @author Anyang
 */
@MappedTypes(List.class)
public class StringListTypeHandler extends BaseTypeHandler<List<String>> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<String> parameter, JdbcType jdbcType) throws SQLException {
        // 1. 使用 JDBC Connection 创建 SQL Array (类型为 "text")
        Array sqlArray = ps.getConnection().createArrayOf("text", parameter.toArray());
        ps.setArray(i, sqlArray);
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        return getListFromSqlArray(rs.getArray(columnName));
    }

    @Override
    public List<String> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        return getListFromSqlArray(rs.getArray(columnIndex));
    }

    @Override
    public List<String> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        return getListFromSqlArray(cs.getArray(columnIndex));
    }

    private List<String> getListFromSqlArray(Array sqlArray) throws SQLException {
        if (sqlArray == null) {
            return null;
        }
        // 2. 将 SQL Array 转回 List<String>
        String[] array = (String[]) sqlArray.getArray();
        return Arrays.asList(array);
    }
}
