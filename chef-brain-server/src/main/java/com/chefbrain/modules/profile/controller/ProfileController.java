package com.chefbrain.modules.profile.controller;

import com.chefbrain.common.domain.R;
import com.chefbrain.modules.profile.dto.ProfileDto;
import com.chefbrain.modules.profile.entity.UserPreference;
import com.chefbrain.modules.profile.service.ProfileAIService;
import com.chefbrain.modules.profile.service.UserPreferenceService;
import com.chefbrain.security.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;

/**
 * 模块二：个性化画像
 * @author Anyang
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/profiles")
public class ProfileController {

    @Autowired
    private UserPreferenceService userPreferenceService;

    @Autowired
    private ProfileAIService profileAIService;

    /**
     * 3.1 获取用户偏好
     * GET /api/v1/profiles/preferences
     */
    @GetMapping("/preferences")
    public R<ProfileDto> getMyPreferences() {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        log.info("开始获取用户 {} 的偏好设置...", currentUserId);

        // 1. (核心) getOrCreate 确保用户首次访问时也能返回
        UserPreference preference = userPreferenceService.getOrCreateByUserId(currentUserId);

        // 2. 转换为 DTO 返回
        ProfileDto profileDto = ProfileDto.fromEntity(preference);

        log.info("成功获取用户 {} 的偏好设置", currentUserId);
        return R.success(profileDto);
    }

    /**
     * 3.2 更新用户偏好 (同步更新 + 异步AI)
     * PUT /api/v1/profiles/preferences
     */
    @PutMapping("/preferences")
    @Transactional
    public R<Void> updateMyPreferences(@RequestBody ProfileDto profileDto) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        log.info("开始更新用户 {} 的偏好设置...", currentUserId);

        // 1. (同步) 获取或创建实体
        UserPreference preference = userPreferenceService.getOrCreateByUserId(currentUserId);

        // 2. (同步) 将 DTO 数据更新到实体
        preference.setTaboos(profileDto.getTaboos());
        preference.setTastes(profileDto.getTastes());
        preference.setHealthGoal(profileDto.getHealthGoal());
        preference.setUpdateTime(OffsetDateTime.now());
        // (注意：不同步更新 preferenceVector)

        // 3. (同步) 保存文本偏好到数据库
        userPreferenceService.updateById(preference);
        log.info("用户 {} 的文本偏好已同步更新", currentUserId);

        // 4. (核心) 触发异步 AI 向量化
        //    (此调用将立即返回，不会阻塞 API 响应)
        profileAIService.updateProfileVectorAsync(currentUserId, preference);

        log.info("用户 {} 的偏好更新请求已处理，AI 向量化已异步触发", currentUserId);

        return R.success("偏好更新成功");
    }
}
