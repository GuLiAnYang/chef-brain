package com.chefbrain.modules.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chefbrain.common.exception.ResourceNotFoundException;
import com.chefbrain.modules.user.dto.AdminUserDto;
import com.chefbrain.modules.user.dto.AdminUserUpdateDto;
import com.chefbrain.modules.user.entity.User;
import com.chefbrain.modules.user.service.AdminUserService;
import com.chefbrain.modules.user.service.UserService;
import com.chefbrain.security.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

/**
 * @author Anyang
 * @version 1.0.0
 * @date 2025/11/09 08:11:38
 * @description 后台管理 - 用户服务实现
 */
@Slf4j
@Service
public class AdminUserServiceImpl implements AdminUserService {

    @Autowired
    private UserService userService;

    @Autowired
    @Lazy
    private PasswordEncoder passwordEncoder;

    @Override
    public Page<AdminUserDto> listUsers(Page<User> pageRequest, String username) {
        log.info("[Admin-User] Service: 正在分页查询用户 (Page: {}, Size: {}, Username: {})",
            pageRequest.getCurrent(), pageRequest.getSize(), username);

        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        if (Strings.isNotBlank(username)) {
            queryWrapper.like(User::getUsername, username);
        }
        queryWrapper.orderByDesc(User::getCreateTime);

        Page<User> userPage = userService.page(pageRequest, queryWrapper);

        Page<AdminUserDto> dtoPage = (Page<AdminUserDto>) userPage.convert(AdminUserDto::fromEntity);

        return dtoPage;
    }

    @Override
    public AdminUserDto updateUser(Long userId, AdminUserUpdateDto updateDto) {
        log.info("[Admin-User] Service: 正在更新用户 ID: {}", userId);

        Long currentAdminId = SecurityUtils.getCurrentUserId();
        if (currentAdminId.equals(userId)) {
            log.warn("[Admin-User] 更新失败 (400): 管理员 {} 尝试修改自己的账户", currentAdminId);
            throw new IllegalArgumentException("操作失败：不能修改自己的角色或状态");
        }

        User user = userService.getById(userId);
        if (user == null) {
            log.warn("[Admin-User] 更新失败 (404): 未找到用户 ID: {}", userId);
            throw new ResourceNotFoundException("更新失败：用户未找到 (ID: " + userId + ")");
        }

        if (updateDto.getRole() == null || (!updateDto.getRole().equals("ROLE_USER") && !updateDto.getRole().equals("ROLE_ADMIN"))) {
            throw new IllegalArgumentException("角色参数无效，必须是 ROLE_USER 或 ROLE_ADMIN");
        }
        if (updateDto.getStatus() == null || (updateDto.getStatus() != 0 && updateDto.getStatus() != 1)) {
            throw new IllegalArgumentException("状态参数无效，必须是 0 (正常) 或 1 (禁用)");
        }

        user.setRole(updateDto.getRole());
        user.setStatus(updateDto.getStatus());
        user.setUpdateTime(OffsetDateTime.now());

        userService.updateById(user);

        log.info("[Admin-User] Service: 成功更新用户 ID: {}", userId);
        return AdminUserDto.fromEntity(user);
    }

    /**
     * (!!) 2. 修改：实现重置密码 (硬编码)
     */
    @Override
    public void resetUserPassword(Long userId) {
        log.info("[Admin-User] Service: 管理员正在重置用户 ID: {} 的密码", userId);

        Long currentAdminId = SecurityUtils.getCurrentUserId();
        if (currentAdminId.equals(userId)) {
            log.warn("[Admin-User] 重置密码失败 (400): 管理员 {} 尝试重置自己的密码", currentAdminId);
            throw new IllegalArgumentException("操作失败：不能在此处重置自己的密码");
        }

        User user = userService.getById(userId);
        if (user == null) {
            log.warn("[Admin-User] 重置密码失败 (404): 未找到用户 ID: {}", userId);
            throw new ResourceNotFoundException("操作失败：用户未找到");
        }

        // (!!) 3. 硬编码新密码
        String newPasswordEncoded = passwordEncoder.encode("Anyang2026");

        // 更新密码
        user.setPassword(newPasswordEncoded);
        userService.updateById(user);

        log.info("[Admin-User] Service: 成功重置用户 ID: {} 的密码为 'AnYang2026'", userId);
    }

    /**
     * (!!) 4. 新增：实现删除用户
     */
    @Override
    public void deleteUser(Long userId) {
        log.info("[Admin-User] Service: 管理员正在删除用户 ID: {}", userId);

        Long currentAdminId = SecurityUtils.getCurrentUserId();
        if (currentAdminId.equals(userId)) {
            log.warn("[Admin-User] 删除失败 (400): 管理员 {} 尝试删除自己", currentAdminId);
            throw new IllegalArgumentException("操作失败：不能删除自己的账户");
        }

        User user = userService.getById(userId);
        if (user == null) {
            log.warn("[Admin-User] 删除失败 (404): 未找到用户 ID: {}", userId);
            throw new ResourceNotFoundException("操作失败：用户未找到");
        }

        boolean deleted = userService.removeById(userId);

        if (deleted) {
            log.info("[Admin-User] Service: 成功删除用户 ID: {}", userId);
        } else {
             log.error("[Admin-User] Service: 删除用户 {} 失败 (removeById 返回 false)", userId);
             throw new RuntimeException("删除用户时发生未知错误");
        }
    }
}
