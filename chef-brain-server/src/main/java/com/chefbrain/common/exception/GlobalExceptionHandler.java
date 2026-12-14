package com.chefbrain.common.exception;

import com.chefbrain.common.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.BadSqlGrammarException;
import org.springframework.messaging.handler.annotation.support.MethodArgumentNotValidException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.InternalAuthenticationServiceException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.util.stream.Collectors;

/**
 * 全局异常处理器
 * 职责：捕获 Controller 抛出的异常，并返回统一的 R 格式 JSON
 * @author Anyang
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    //捕获 @Valid 校验失败 (400)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        // 从异常中提取所有字段的校验错误信息
        String errorMessage = e.getBindingResult().getFieldErrors().stream()
                .map(fieldError -> String.format("'%s': %s",
                        fieldError.getField(),
                        fieldError.getDefaultMessage()))
                .collect(Collectors.joining(", "));

        log.warn("参数校验失败 (400 - @Valid): {}", errorMessage);
        return R.badRequest("参数校验失败: " + errorMessage);
    }
    /**
     * (最常用) 捕获 400 Bad Request (例如：参数校验失败)
     * (我们稍后会添加具体的 ValidationException 处理)
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(IllegalArgumentException.class)
    public R<Void> handleIllegalArgumentException(IllegalArgumentException e) {
        log.warn("业务逻辑异常 (400): {}", e.getMessage());
        return R.badRequest(e.getMessage());
    }

    /**
     * (登录专用) 捕获 401 Bad Credentials
     * (当 AuthenticationManager 校验用户名或密码失败时抛出)
     */
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler(BadCredentialsException.class)
    public R<Void> handleBadCredentialsException(BadCredentialsException e) {
        log.warn("登录失败 (401 - 凭证错误): {}", e.getMessage());

        return R.unauthorized("用户名或密码错误");
    }
    /**
     * (登录专用) 捕获 401 账户禁用
     * (当 UserDetailsServiceImpl 抛出 DisabledException 时)
     */
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ExceptionHandler({DisabledException.class, InternalAuthenticationServiceException.class})
    public R<Void> handleDisabledException(Exception e) {
        // 检查是否是由 DisabledException 引起的
        if (e instanceof DisabledException || (e.getCause() instanceof DisabledException)) {
            log.warn("登录失败 (401 - 账户禁用): {}", e.getMessage());
            // 返回特定的错误信息
            return R.unauthorized("该账户已被禁用，请联系管理员");
        }

        // 如果是其他 InternalAuthenticationServiceException，按 500 处理
        log.error("系统内部认证异常 (500):", e);
        return R.internalError("系统认证时发生内部错误");
    }

    /**
     * 捕获 400 Bad Request (文件大小超限)
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public R<Void> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException e) {
        log.warn("文件上传失败 (400 - 文件过大): {}", e.getMessage());
        // (!! 您可以在这里从 e.getMaxUploadSize() 获取精确的限制大小)
        return R.badRequest("上传失败：文件大小超过限制 (最大 10MB)");
    }
    /**
     * 捕获 404 Not Found
     */
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(ResourceNotFoundException.class)
    public R<Void> handleResourceNotFoundException(ResourceNotFoundException e) {
        log.warn("资源未找到 (404): {}", e.getMessage());
        return R.notFound(e.getMessage());
    }
    /**
     * 捕获 400 Bad Request (路径参数类型不匹配)
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public R<Void> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e) {
        log.warn("URL 参数类型错误 (400): {}", e.getMessage());
        // 返回一个更友好的 400 错误
        return R.badRequest("请求参数的类型不正确 (ID 必须是数字)");
    }

    /**
     * 捕获 400 Bad Request (JSON 格式错误)
     * (例如: 期望 {...} 却收到了 [...]，反之亦然)
     */
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public R<Void> handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        log.warn("JSON 解析失败 (400): {}", e.getMessage());

        // 检查根本原因
        String causeMessage = e.getLocalizedMessage();
        if (causeMessage.contains("from Array value")) {
            return R.badRequest("JSON 格式错误: 期望一个对象 {...}，但收到了一个数组 [...]");
        }
        if (causeMessage.contains("from Object value")) {
            return R.badRequest("JSON 格式错误: 期望一个数组 [...]，但收到了一个对象 {...}");
        }

        return R.badRequest("请求体 JSON 格式错误");
    }

    /**
     * (核心) 捕获 403 Forbidden (权限不足)
     * (当 @PreAuthorize 注解校验失败时, 会抛出此异常)
     */
    @ResponseStatus(HttpStatus.FORBIDDEN)
    @ExceptionHandler(AccessDeniedException.class)
    public R<Void> handleAccessDeniedException(AccessDeniedException e) {
        // 这将捕获日志中显示的 org.springframework.security.access.AccessDeniedException
        log.warn("权限不足 (403 - @PreAuthorize): {}", e.getMessage());
        // 返回与 JwtAccessDeniedHandler 一致的 403 响应
        return R.error(403, "权限不足，禁止访问");
    }

    /**
     * 捕获 500 (数据库 SQL 错误)
     * (例如: 表不存在, SQL 语法错误)
     */
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(BadSqlGrammarException.class)
    public R<Void> handleBadSqlGrammarException(BadSqlGrammarException e) {
        // 这是一个严重的后端问题 (表不存在或 SQL 语法错误)
        log.error("严重数据库错误 (500 - Bad SQL):", e);

        // 不要向前端暴露 "relation ... does not exist"
        return R.internalError("数据库内部错误，请联系管理员检查配置");
    }

    /**
     * 捕获 405 (请求方法不支持)
     */
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public R<Void> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e) {
        log.warn("请求方法不支持 (405): {}", e.getMessage());
        return R.error(405, "请求方法 '" + e.getMethod() + "' 不支持");
    }
    /**
     * 捕获 500 (AI/外部服务调用失败)
     * (例如: API Key 错误, 网络不通, 服务超时)
     */
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(RestClientException.class)
    public R<Void> handleRestClientException(RestClientException e) {
        // 这是调用外部 API (通义千问) 时发生的网络或认证错误
        log.error("严重外部 API 调用错误 (500 - RestClientException): {}", e.getMessage());

        // (Caused by: java.net.HttpRetryException: cannot retry due to server authentication)
        if (e.getMessage() != null && e.getMessage().contains("authentication")) {
            return R.internalError("AI 服务认证失败，请检查 API Key 配置");
        }
        return R.internalError("AI 服务暂不可用，请检查网络或联系管理员");
    }

    // (!!) 3. 新增：捕获数据库唯一约束冲突 (400)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(DuplicateKeyException.class)
    public R<Void> handleDuplicateKeyException(DuplicateKeyException e) {
        String errorMessage = "数据重复，无法保存";
        String detailedMessage = e.getCause() != null ? e.getCause().getMessage() : e.getMessage();

        if (detailedMessage != null) {
            if (detailedMessage.contains("sys_user_email_key")) {
                errorMessage = "该邮箱已被注册";
            } else if (detailedMessage.contains("sys_user_username_key")) {
                errorMessage = "该用户名已被注册";
            }
        }
        log.warn("数据库唯一约束冲突 (400): {}", detailedMessage);
        return R.badRequest(errorMessage);
    }

    /**
     * (兜底) 捕获所有其他未处理的异常 (500)
     */
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    @ExceptionHandler(Exception.class)
    public R<Void> handleException(Exception e) {
        log.error("系统内部异常 (500):", e);
        return R.internalError("系统错误，请联系管理员更改");
    }
}
