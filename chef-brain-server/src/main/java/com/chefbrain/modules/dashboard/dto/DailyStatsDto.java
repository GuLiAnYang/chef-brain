package com.chefbrain.modules.dashboard.dto;

import lombok.Data;

/**
 * (Admin) ECharts 每日统计 DTO
 * 用于封装 SQL 聚合查询的结果
 * @author Anyang
 */
@Data
public class DailyStatsDto {
    /**
     * 日期 (e.g., "2025-11-09")
     */
    private String date;

    /**
     * 计数值 (e.g., 5)
     */
    private Long count;
}
