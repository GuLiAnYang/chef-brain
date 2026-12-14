package com.chefbrain.modules.user.controller;

import com.chefbrain.common.domain.R;
import com.chefbrain.modules.user.dto.UpdatePasswordDto;
import com.chefbrain.modules.user.dto.UpdateProfileDto;
import com.chefbrain.modules.user.dto.UserInfoDto;
import com.chefbrain.modules.user.entity.User;
import com.chefbrain.modules.user.service.UserService;
import com.chefbrain.security.utils.SecurityUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
// import jakarta.validation.Valid;

/**
 * 模块一：用户模块 (UC-USR)
 * @author Anyang
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * 2.3 获取当前用户信息
     * GET /api/v1/users/me
     */
    @GetMapping("/me")
    public R<UserInfoDto> getMyInfo() {
        User currentUser = SecurityUtils.getCurrentUser();
        log.info("用户 {} 正在获取 /users/me 信息", currentUser.getUsername());
        UserInfoDto dto = UserInfoDto.fromEntity(currentUser);
        return R.success(dto);
    }

    /**
     * (!!) 7. 新增：更新个人资料
     * PUT /api/v1/users/me/profile
     */
    @PutMapping("/me/profile")
    public R<UserInfoDto> updateProfileInfo(@RequestBody UpdateProfileDto updateDto) {
        Long currentUserId = SecurityUtils.getCurrentUserId();

        User updatedUser = userService.updateProfileInfo(currentUserId, updateDto);

        // 返回更新后的 DTO，以便 Pinia 刷新
        return R.success("资料更新成功", UserInfoDto.fromEntity(updatedUser));
    }

    /**
     * (!!) 8. 修改：修改密码 (V2: 无需旧密码)
     * PUT /api/v1/users/me/password
     */
    @PutMapping("/me/password")
    public R<Void> updatePassword(@RequestBody UpdatePasswordDto updateDto) {
        Long currentUserId = SecurityUtils.getCurrentUserId();

        userService.updatePassword(currentUserId, updateDto);

        return R.success("密码修改成功");
    }
}
