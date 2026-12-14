package com.chefbrain.modules.recipe.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.chefbrain.config.VectorTypeHandler;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZonedDateTime;
import java.util.List;

/**
 * 菜谱表
 * 对应 recipe 表
 * @author Anyang
 */
@Data
@TableName(value = "recipe", autoResultMap = true)
public class Recipe implements Serializable {

    @TableId(value = "recipe_id", type = IdType.AUTO)
    private Long recipeId;

    private String name;

    private String description;

    private String ingredients;

    private String steps; // 存储详细步骤

    private String taste; // 口味, e.g., "辣"

    // (!!) 1. 新增 cover 字段
    private String cover; // 菜谱封面图片 URL

    /**
     * 核心：菜谱向量
     * 由 Spring AI (Ollama/Llama3) EmbeddingClient 生成
     * 需要 MybatisTypeHandler (List<Double> -> vector)
     */
    @TableField(typeHandler = VectorTypeHandler.class)
    private List<Double> recipeVector;

    private OffsetDateTime createTime;

    private OffsetDateTime updateTime;
}
