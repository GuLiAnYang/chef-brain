package com.chefbrain.config;

import com.pgvector.PGvector;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * MyBatis TypeHandler for List<Double> <-> PGVector (vector type)
 * 处理菜谱向量、用户画像向量
 * @author Anyang
 */
@MappedTypes(List.class)
public class VectorTypeHandler extends BaseTypeHandler<List<Double>> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, List<Double> parameter, JdbcType jdbcType) throws SQLException {
        // 1. 将 List<Double> 转换为 float[]
        float[] vecArray = new float[parameter.size()];
        for (int j = 0; j < parameter.size(); j++) {
            vecArray[j] = parameter.get(j).floatValue();
        }
        PGvector pgVector = new PGvector(vecArray);

        ps.setObject(i, pgVector);
    }

    @Override
    public List<Double> getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String vectorString = rs.getString(columnName);
        return parseVector(vectorString);
    }

    @Override
    public List<Double> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String vectorString = rs.getString(columnIndex);
        return parseVector(vectorString);
    }

    @Override
    public List<Double> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String vectorString = cs.getString(columnIndex);
        return parseVector(vectorString);
    }

    /**
     * 将从数据库读取的 "[1.0,2.0,3.0]" 格式字符串转换为 List<Double>
     */
    private List<Double> parseVector(String vectorString) {
        if (vectorString == null || vectorString.isEmpty()) {
            return null;
        }

        // 移除方括号
        vectorString = vectorString.substring(1, vectorString.length() - 1);
        if (vectorString.isEmpty()) {
            return new ArrayList<>();
        }

        String[] numbers = vectorString.split(",");
        List<Double> resultList = new ArrayList<>(numbers.length);
        for (String number : numbers) {
            resultList.add(Double.parseDouble(number.trim()));
        }
        return resultList;
    }
}
