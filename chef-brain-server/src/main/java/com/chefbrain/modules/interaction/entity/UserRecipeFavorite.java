package com.chefbrain.modules.interaction.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 实体类: 用户菜谱收藏
 * 对应 user_recipe_favorite 表
 * 使用 MyMetaObjectHandler 自动填充 createTime
 * @author Anyang
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("user_recipe_favorite")
public class UserRecipeFavorite implements Serializable {

    // 复合主键, Mybatis-Plus 通常需要一个 @TableId
    // (将 userId 标记为 Id, 但在逻辑中依赖复合键)
    @TableId
    private Long userId;

    private Long recipeId;

    private OffsetDateTime createTime;
}
