package com.chefbrain.modules.profile.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chefbrain.modules.profile.entity.UserPreference;
import com.chefbrain.modules.profile.mapper.UserPreferenceMapper;
import com.chefbrain.modules.profile.service.UserPreferenceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;

/**
 * 用户偏好服务实现
 * @author Anyang
 */
@Slf4j
@Service
public class UserPreferenceServiceImpl extends ServiceImpl<UserPreferenceMapper, UserPreference> implements UserPreferenceService {

    @Override
    public UserPreference getByUserId(Long userId) {
        log.debug("正在查询用户 {} 的偏好...", userId);
        LambdaQueryWrapper<UserPreference> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserPreference::getUserId, userId);
        return this.getOne(queryWrapper);
    }

    /**
     * (核心) 获取或创建用户偏好
     * 使用 "double-checked locking" (双重检查锁定) 的思想，确保高并发下只创建一个偏好
     */
    @Override
    @Transactional
    public UserPreference getOrCreateByUserId(Long userId) {
        log.info("正在获取或创建用户 {} 的偏好设置...", userId);

        // 1. 尝试查询
        UserPreference preference = getByUserId(userId);

        if (preference != null) {
            log.debug("用户 {} 的偏好已存在", userId);
            return preference;
        }

        // 2. 如果不存在 (preference == null)，则尝试创建
        // (使用 synchronized 块确保线程安全)
        synchronized (this) {
            // 2.1 再次检查 (DCL)
            preference = getByUserId(userId);
            if (preference != null) {
                log.debug("(DCL) 用户 {} 的偏好在等待锁期间已被创建", userId);
                return preference;
            }

            // 2.2 确认不存在，创建新实体
            log.info("用户 {} 的偏好不存在，正在创建新的默认偏好...", userId);
            preference = new UserPreference();
            preference.setUserId(userId);
            // (taboos, tastes, preferenceVector 默认为 null)

            this.save(preference);
            log.info("用户 {} 的新偏好已成功创建，ID: {}", userId, preference.getPreferenceId());
            return preference;
        }
    }
}
