package com.chefbrain.modules.tools.dto;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonValue; // 1. 导入 @JsonValue
import lombok.Data;
import java.util.HashMap;
import java.util.Map;

/**
 * 周餐桌计划 请求 DTO
 * (使用 Map 灵活接收 "monday", "tuesday" 等)
 * @author Anyang
 */
@Data
public class MealPlanDto {

    // (核心)
    // 我们不定义 "monday", "tuesday" 等固定字段
    // 而是使用一个 Map 来捕获所有日期键
    private Map<String, DayPlanDto> days = new HashMap<>();

    // (Jackson 注解) 当遇到任何未匹配的字段 (如 "monday")
    // 将其作为键 (String)，值 (DayPlanDto) 放入 "days" Map 中
    // PUT /api/v1/tools/meal-plan 接口可以接收 { "monday": ... } 扁平结构
    @JsonAnySetter
    public void setDayPlan(String day, DayPlanDto plan) {
        days.put(day, plan);
    }


    // 这告诉 Jackson 在序列化此对象时 (例如 GET 响应)
    // 不序列化 MealPlanDto 本身, 而是序列化此方法的返回值 (即 Map)
    //  GET /api/v1/tools/meal-plan 响应变为 { "monday": ... } 扁平结构
    @JsonValue
    public Map<String, DayPlanDto> getDays() {
        return days;
    }
}
