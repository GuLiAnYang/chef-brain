package com.chefbrain.modules.interaction.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 实体类: 菜谱评论
 * 对应 recipe_review 表
 * @author Anyang
 */
@Data
@TableName("recipe_review")
public class RecipeReview implements Serializable {

    @TableId(value = "review_id", type = IdType.AUTO)
    private Long reviewId;

    private Long recipeId;

    private Long userId;

    private Integer score; // 对应 SMALLINT

    private String comment; // 对应 TEXT

    private OffsetDateTime createTime;
}
