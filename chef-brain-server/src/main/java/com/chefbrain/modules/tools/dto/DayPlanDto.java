package com.chefbrain.modules.tools.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 嵌套 DTO，用于 MealPlanDto
 * e.g., { "lunch": [101, 102], "dinner": [103] }
 * @author Anyang
 */
@Data
public class DayPlanDto {
    private List<Long> lunch; // 菜谱 ID 列表
    private List<Long> dinner; // 菜谱 ID 列表

    /**
     * 3.添加自定义 Setter
     * 解决 "Cannot deserialize value of type ... from Integer value"
     * 允许 Jackson 将 "lunch": 101 (旧) 和 "lunch": [101] (新) 都正确反序列化
     */
    @JsonSetter("lunch")
    public void setLunch(Object data) {
        this.lunch = convertToList(data);
    }

    /**
     *  4. 为 dinner 添加自定义 Setter
     */
    @JsonSetter("dinner")
    public void setDinner(Object data) {
        this.dinner = convertToList(data);
    }

    /**
     * 辅助方法：将 Integer 或 List<Integer> 统一转为 List<Long>
     */
    private List<Long> convertToList(Object obj) {
        if (obj == null) {
            return new ArrayList<>(); // (保持非 null)
        }

        // (情况 1) 数据已经是 List (e.g., [101, 102])
        if (obj instanceof List) {
            // Jackson 可能将其解析为 List<Integer>，我们强制转为 List<Long>
            return ((List<?>) obj).stream()
                    .map(item -> ((Number) item).longValue())
                    .collect(Collectors.toList());
        }

        // (情况 2) 数据是旧格式 (e.g., 101)
        if (obj instanceof Integer || obj instanceof Long) {
            return new ArrayList<>(List.of(((Number) obj).longValue()));
        }

        return new ArrayList<>();
    }
}
