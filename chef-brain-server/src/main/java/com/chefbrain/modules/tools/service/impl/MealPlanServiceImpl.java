package com.chefbrain.modules.tools.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chefbrain.common.exception.ResourceNotFoundException;
import com.chefbrain.modules.recipe.entity.Recipe;
import com.chefbrain.modules.recipe.service.RecipeService;
import com.chefbrain.modules.tools.dto.DayPlanDto;
import com.chefbrain.modules.tools.dto.MealPlanDto;
import com.chefbrain.modules.tools.entity.UserMealPlan;
import com.chefbrain.modules.tools.mapper.UserMealPlanMapper;
import com.chefbrain.modules.tools.service.MealPlanService;
import com.fasterxml.jackson.databind.ObjectMapper; // (!! 1. 导入 ObjectMapper !!)
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author Anyang
 * @version 1.0.0
 * @date 2025/11/09 08:11:56
 * @description
 */
@Slf4j
@Service
public class MealPlanServiceImpl implements MealPlanService {

    @Autowired
    private UserMealPlanMapper mealPlanMapper;

    @Autowired
    private RecipeService recipeService;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    @Transactional
    public void updateMealPlan(Long userId, MealPlanDto mealPlanDto) {
        log.info("[Tools-Plan] 用户 {} 正在更新餐桌计划 (UC-TOOL-02)...", userId);

        // 1. (核心校验) 校验 DTO 中的所有 Recipe IDs 是否都有效
        validateRecipeIds(mealPlanDto);

        // 2. (Upsert 逻辑) 查找现有计划
        UserMealPlan existingPlan = mealPlanMapper.selectById(userId);

        if (existingPlan != null) {
            // 3.1 (Update)
            log.debug("[Tools-Plan] 用户 {} 存在旧计划，执行 UPDATE...", userId);
            existingPlan.setPlanData(convertDtoToMap(mealPlanDto));
            existingPlan.setUpdateTime(OffsetDateTime.now());
            mealPlanMapper.updateById(existingPlan);
        } else {
            // 3.2 (Insert)
            log.debug("[Tools-Plan] 用户 {} 无计划，执行 INSERT...", userId);
            UserMealPlan newPlan = new UserMealPlan();
            newPlan.setUserId(userId);
            newPlan.setPlanData(convertDtoToMap(mealPlanDto));
            // (create_time 和 update_time 将由数据库或 MyMetaObjectHandler 自动填充)
            mealPlanMapper.insert(newPlan);
        }
        log.info("[Tools-Plan] 用户 {} 餐桌计划更新成功", userId);
    }

    @Override
    public MealPlanDto getMealPlan(Long userId) {
        log.info("[Tools-Plan] 用户 {} 正在获取餐桌计划...", userId);

        UserMealPlan plan = mealPlanMapper.selectById(userId);

        if (plan == null || plan.getPlanData() == null) {
            log.info("[Tools-Plan] 用户 {} 没有餐桌计划", userId);
            return new MealPlanDto();
        }

        Map<String, Object> rawData = plan.getPlanData();

        MealPlanDto resultDto = new MealPlanDto();
        Map<String, DayPlanDto> dayPlans = rawData.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> objectMapper.convertValue(entry.getValue(), DayPlanDto.class)
                ));
        resultDto.setDays(dayPlans);

        return resultDto;
    }

    /**
     * 辅助方法：将 DTO 转换为 Map<String, Object> 以便存入实体
     */
    private Map<String, Object> convertDtoToMap(MealPlanDto dto) {
        // (DTO 的 Map 已经是 Map<String, DayPlanDto>，
        // JsonbTypeHandler 可以直接处理 Map<String, DayPlanDto>，
        // 但为安全起见，转为 Map<String, Object>)
        return dto.getDays().entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    /**
     * 辅助方法：校验 MealPlanDto 中的所有菜谱 ID 均存在
     */
    private void validateRecipeIds(MealPlanDto mealPlanDto) {
        if (mealPlanDto == null || mealPlanDto.getDays() == null) {
            return; // 空计划，无需校验
        }

        Set<Long> recipeIds = new HashSet<>();
        // (!!) 遍历 Map (e.g., "monday" -> DayPlanDto)
        for (DayPlanDto day : mealPlanDto.getDays().values()) {
            // (!!) 检查 lunch 列表
            if (day.getLunch() != null && !day.getLunch().isEmpty()) {
                recipeIds.addAll(day.getLunch());
            }
            // (!!) 检查 dinner 列表
            if (day.getDinner() != null && !day.getDinner().isEmpty()) {
                recipeIds.addAll(day.getDinner());
            }
        }

        if (recipeIds.isEmpty()) {
            log.debug("[Tools-Plan] 计划为空，跳过 ID 校验");
            return;
        }

        // 移除 null (如果 DTO 传入 [101, null])
        recipeIds.remove(null);

        // (MyBatis-Plus 批量校验 保持不变)
        LambdaQueryWrapper<Recipe> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(Recipe::getRecipeId, recipeIds);
        long count = recipeService.count(wrapper);

        if (count != recipeIds.size()) {
            log.warn("[Tools-Plan] 校验失败 (404): 计划中包含无效的菜谱 ID。期望: {}, 实际找到: {}",
                    recipeIds.size(), count);
            throw new ResourceNotFoundException("保存失败：计划中包含一个或多个不存在的菜谱 ID");
        }

        log.debug("[Tools-Plan] 成功校验 {} 个菜谱 ID", count);
    }
}
