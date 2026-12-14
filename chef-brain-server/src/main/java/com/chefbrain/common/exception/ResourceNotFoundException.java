package com.chefbrain.common.exception;

/**
 * 自定义异常：资源未找到 (404)
 * (例如：查询一个不存在的 recipeId)
 * @author Anyang
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
