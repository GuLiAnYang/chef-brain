package com.chefbrain.modules.user.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chefbrain.modules.user.dto.AdminUserDto;
import com.chefbrain.modules.user.dto.AdminUserUpdateDto;
import com.chefbrain.modules.user.entity.User;

/**
 * (Admin) UC-ADM-02 后台用户管理服务接口
 * @author Anyang
 */
public interface AdminUserService {

    /**
     * (Admin) 分页获取用户列表
     * @param pageRequest 分页请求
     * @param username (!!) 2. 新增搜索参数
     * @return 包含安全 DTO 的分页结果
     */
    Page<AdminUserDto> listUsers(Page<User> pageRequest, String username);

    /**
     * (Admin) 更新用户信息 (角色/状态)
     * @param userId 要更新的用户ID
     * @param updateDto 包含新角色和状态的 DTO
     * @return 更新后的安全 DTO
     */
    AdminUserDto updateUser(Long userId, AdminUserUpdateDto updateDto);

    /**
     * (!!) 3. 修改：(Admin) 重置用户密码 (不再需要 DTO)
     * @param userId 目标用户ID
     */
    void resetUserPassword(Long userId);

    /**
     * (!!) 4. 新增：(Admin) 删除用户
     * @param userId 目标用户ID
     */
    void deleteUser(Long userId);
}
