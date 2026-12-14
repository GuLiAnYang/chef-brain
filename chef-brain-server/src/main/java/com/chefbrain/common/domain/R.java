package com.chefbrain.common.domain;

import lombok.Data;
import java.io.Serializable;

/**
 * 统一响应封装 (R<T>)
 * 严格遵循《接口文档》 定义的通用响应格式
 *
 * @author Anyang
 * @param <T> data 字段的类型
 */
@Data
public class R<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 响应码 (e.g., 200, 400, 401, 500)
     *
     */
    private int code;

    /**
     * 响应消息 (e.g., "success", "错误信息描述")
     *
     */
    private String message;

    /**
     * 响应数据 (e.g., { "token": "..." } or [ { "recipeId": ... } ])
     *
     */
    private T data;

    // -------------------- 构造方法 --------------------

    private R(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // -------------------- 静态工厂方法 (成功) --------------------

    /**
     * 成功 (带数据)
     */
    public static <T> R<T> success(T data) {
        return new R<>(200, "success", data);
    }

    /**
     * 成功 (不带数据，例如 注册成功)
     */
    public static <T> R<T> success(String message) {
        return new R<>(200, message, null);
    }

    /**
     * 成功 (带数据和自定义消息)
     */
    public static <T> R<T> success(String message, T data) {
        return new R<>(200, message, data);
    }

    // -------------------- 静态工厂方法 (失败) --------------------

    /**
     * 失败 (通用)
     */
    public static <T> R<T> error(int code, String message) {
        return new R<>(code, message, null);
    }

    /**
     * 失败 (400 Bad Request)
     */
    public static <T> R<T> badRequest(String message) {
        return new R<>(400, message, null);
    }

    /**
     * 失败 (401 Unauthorized)
     * (虽然 SecurityConfig 已处理，但在逻辑中也可能需要)
     */
    public static <T> R<T> unauthorized(String message) {
        return new R<>(401, message, null);
    }

    /**
     * 失败 (404 Not Found)
     */
    public static <T> R<T> notFound(String message) {
        return new R<>(404, message, null);
    }

    /**
     * 失败 (500 Internal Server Error)
     */
    public static <T> R<T> internalError(String message) {
        return new R<>(500, message, null);
    }
}
