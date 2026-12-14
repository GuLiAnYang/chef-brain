package com.chefbrain.modules.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.chefbrain.modules.user.dto.UpdatePasswordDto;
import com.chefbrain.modules.user.dto.UpdateProfileDto;
import com.chefbrain.modules.user.entity.User;

/**
 * 用户服务接口
 * @author Anyang
 */
public interface UserService extends IService<User> {

    /**
     * 根据用户名查找用户 (用于登录和安全认证)
     * @param username 用户名
     * @return User 实体，如果不存在则返回 null
     */
    User findByUsername(String username);

    /**
     * 1. 新增：根据邮箱查找用户
     * @param email 邮箱
     * @return User 实体，如果不存在则返回 null
     */
    User findByEmail(String email);

    /**
     * 3. 新增：更新用户个人资料 (用户名/邮箱)
     * @param userId 当前用户ID
     * @param updateDto 包含新数据的 DTO
     * @return 更新后的 User 实体 (用于刷新前端 Store)
     */
    User updateProfileInfo(Long userId, UpdateProfileDto updateDto);

    /**
     * 4. 新增：修改当前用户密码
     * @param userId 当前用户ID
     * @param updateDto 包含新旧密码的 DTO
     */
    void updatePassword(Long userId, UpdatePasswordDto updateDto);
}
