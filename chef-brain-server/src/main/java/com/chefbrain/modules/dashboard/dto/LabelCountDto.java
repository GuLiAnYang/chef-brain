package com.chefbrain.modules.dashboard.dto;

import lombok.Data;

/**
 * (Admin) 通用统计 DTO
 * 用于 ECharts 饼图 (e.g., 口味, 健康目标)
 * @author Anyang
 */
@Data
public class LabelCountDto {
    private String name;
    private Long count;
}
