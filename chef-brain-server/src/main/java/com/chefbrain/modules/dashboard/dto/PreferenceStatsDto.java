package com.chefbrain.modules.dashboard.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * (Admin) 偏好统计 DTO
 * @author Anyang
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PreferenceStatsDto {
    private List<LabelCountDto> tasteStats;
    private List<LabelCountDto> goalStats;
}
