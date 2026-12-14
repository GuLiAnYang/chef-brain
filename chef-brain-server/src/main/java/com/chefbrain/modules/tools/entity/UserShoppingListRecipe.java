package com.chefbrain.modules.tools.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 实体类: 用户购物清单-菜谱关联表
 * 对应 user_shopping_list_recipe 表
 * @author Anyang
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@TableName("user_shopping_list_recipe")
public class UserShoppingListRecipe implements Serializable {

    @TableId
    private Long userId;

    private Long recipeId;

    private OffsetDateTime createTime;
}
