package com.chefbrain.modules.user.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chefbrain.common.domain.R;
// (!!) 1. 移除不再需要的 DTO
// import com.chefbrain.modules.user.dto.AdminResetPasswordDto;
import com.chefbrain.modules.user.dto.AdminUserDto;
import com.chefbrain.modules.user.dto.AdminUserUpdateDto;
import com.chefbrain.modules.user.entity.User;
import com.chefbrain.modules.user.service.AdminUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 模块七：后台管理 (UC-ADM-02 用户管理)
 * @author Anyang
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    @Autowired
    private AdminUserService adminUserService;

    /**
     * (Admin) 分页获取所有用户 (支持搜索)
     * GET /api/v1/admin/users
     */
    @GetMapping
    public R<Page<AdminUserDto>> listAllUsers(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size,
            @RequestParam(required = false) String username // (!!) 2. 添加 username 参数
    ) {

        log.info("收到 (Admin) 分页获取用户 (UC-ADM-02) 请求: page={}, size={}, username={}", page, size, username);
        Page<User> pageRequest = new Page<>(page, size);

        Page<AdminUserDto> resultPage = adminUserService.listUsers(pageRequest, username); // (!!) 3. 传入参数

        return R.success(resultPage);
    }

    /**
     * (Admin) 更新用户信息 (角色/状态)
     * PUT /api/v1/admin/users/{id}
     */
    @PutMapping("/{id}")
    public R<AdminUserDto> updateUser(
            @PathVariable Long id,
            @RequestBody AdminUserUpdateDto updateDto) { // (!!) 建议添加 @Valid

        log.info("收到 (Admin) 更新用户 (UC-ADM-02) 请求, ID: {}", id);

        AdminUserDto updatedUser = adminUserService.updateUser(id, updateDto);

        return R.success("用户更新成功", updatedUser);
    }

    /**
     * (!!) 4. 修改：(Admin) 重置用户密码 (V2: 无 Body)
     * POST /api/v1/admin/users/{id}/reset-password
     */
    @PostMapping("/{id}/reset-password") // (!!) 5. 更改为 POST 和新路径
    public R<Void> resetPassword(
            @PathVariable Long id) { // (!!) 6. 移除 @RequestBody

        log.info("收到 (Admin) 重置用户 ID: {} 密码的请求 (重置为 'Anyang2026')", id);

        adminUserService.resetUserPassword(id); // (!!) 7. 调用新 service

        return R.success("密码重置成功 (新密码: Anyang2026)");
    }

    /**
     * (!!) 5. 新增：(Admin) 删除用户
     * DELETE /api/v1/admin/users/{id}
     */
    @DeleteMapping("/{id}")
    public R<Void> deleteUser(@PathVariable Long id) {
        log.info("收到 (Admin) 删除用户 ID: {} 的请求", id);

        adminUserService.deleteUser(id);

        return R.success("用户删除成功");
    }
}
