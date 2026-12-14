package com.chefbrain.modules.profile.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chefbrain.modules.profile.entity.UserPreference;

/**
 * 用户偏好服务接口 (UC-PRF)
 * @author Anyang
 */
public interface UserPreferenceService extends IService<UserPreference> {

    /**
     * (核心) 获取或创建指定用户的偏好设置
     *
     * @param userId 用户ID
     * @return UserPreference 实体 (如果不存在，则会创建一个新的空实体并返回)
     */
    UserPreference getOrCreateByUserId(Long userId);

    /**
     * 根据用户ID获取偏好 (简单查询)
     *
     * @param userId 用户ID
     * @return UserPreference 实体 (可能为 null)
     */
    UserPreference getByUserId(Long userId);
}
