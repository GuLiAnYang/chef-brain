package com.chefbrain.modules.user.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;

/**
 * 系统用户表
 * 对应 sys_user 表
 */
@Data
@TableName("sys_user")
public class User implements Serializable {

    @TableId(value = "user_id", type = IdType.AUTO)
    private Long userId;

    private String username;

    private String password;

    private String email;

    private String role;

    private Integer status; // 对应数据库 (0=正常, 1=禁用)

    private OffsetDateTime createTime;

    private OffsetDateTime updateTime;
}
