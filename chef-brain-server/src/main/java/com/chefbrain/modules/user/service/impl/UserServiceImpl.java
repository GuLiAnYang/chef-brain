package com.chefbrain.modules.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.chefbrain.modules.user.dto.UpdatePasswordDto;
import com.chefbrain.modules.user.dto.UpdateProfileDto;
import com.chefbrain.modules.user.entity.User;
import com.chefbrain.modules.user.mapper.UserMapper;
import com.chefbrain.modules.user.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户服务实现
 * @author Anyang
 */
@Slf4j
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    @Autowired
    @Lazy
    private PasswordEncoder passwordEncoder;

    @Override
    public User findByUsername(String username) {
        log.debug("正在查询用户: {}", username);
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        User user = this.getOne(queryWrapper);

        if (user == null) {
            log.debug("未找到用户: {}", username);
        } else {
            log.debug("已找到用户: {}, ID: {}", user.getUsername(), user.getUserId());
        }
        return user;
    }

    /**
     * (!!) 2. 新增：实现 findByEmail
     */
    @Override
    public User findByEmail(String email) {
        log.debug("正在查询邮箱: {}", email);
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getEmail, email);
        User user = this.getOne(queryWrapper);
        if (user == null) {
            log.debug("未找到邮箱: {}", email);
        }
        return user;
    }

    /**
     * 6. 实现更新个人资料
     */
    @Override
    @Transactional
    public User updateProfileInfo(Long userId, UpdateProfileDto updateDto) {
        log.info("用户 {} 正在更新个人资料...", userId);
        User user = this.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 检查用户名是否更改并冲突
        if (!user.getUsername().equals(updateDto.getUsername())) {
            LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<>();
            userWrapper.eq(User::getUsername, updateDto.getUsername())
                       .ne(User::getUserId, userId); // (!!) 排除自己
            if (this.exists(userWrapper)) {
                throw new IllegalArgumentException("更新失败：用户名 '" + updateDto.getUsername() + "' 已被占用");
            }
            user.setUsername(updateDto.getUsername());
        }

        // 检查邮箱是否更改并冲突
        if (updateDto.getEmail() != null && !user.getEmail().equals(updateDto.getEmail())) {
            LambdaQueryWrapper<User> emailWrapper = new LambdaQueryWrapper<>();
            emailWrapper.eq(User::getEmail, updateDto.getEmail())
                        .ne(User::getUserId, userId);
            if (this.exists(emailWrapper)) {
                throw new IllegalArgumentException("更新失败：邮箱 '" + updateDto.getEmail() + "' 已被占用");
            }
            user.setEmail(updateDto.getEmail());
        }

        this.updateById(user);
        log.info("用户 {} 个人资料更新成功", userId);
        return user;
    }

    /**
     * 7. (!!) V2 修改：实现修改密码 (无需旧密码)
     */
    @Override
    @Transactional
    public void updatePassword(Long userId, UpdatePasswordDto updateDto) {
        log.info("用户 {} 正在(免旧密码)修改密码...", userId);
        User user = this.getById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 2. 校验新密码
        if (Strings.isBlank(updateDto.getNewPassword()) || updateDto.getNewPassword().length() < 6) {
             throw new IllegalArgumentException("新密码长度不能少于6位");
        }

        // 3. 更新密码
        user.setPassword(passwordEncoder.encode(updateDto.getNewPassword()));
        this.updateById(user);

        log.info("用户 {} 密码修改成功", userId);
    }
}
