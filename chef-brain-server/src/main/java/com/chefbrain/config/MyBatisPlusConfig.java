package com.chefbrain.config;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.apache.ibatis.reflection.MetaObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import java.time.OffsetDateTime;

/**
 * MyBatis-Plus 配置类
 * @author Anyang
 * @version 1.0.0
 * @date 2025/05/18
 */
@Configuration
@EnableTransactionManagement
public class MyBatisPlusConfig {

    private static final Logger log = LoggerFactory.getLogger(MyBatisPlusConfig.class);

    /**
     * MyBatis-Plus 拦截器配置
     * 分页插件。
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor mybatisPlusInterceptor = new MybatisPlusInterceptor();
        // 分页插件
        mybatisPlusInterceptor.addInnerInterceptor(new PaginationInnerInterceptor());
        return mybatisPlusInterceptor;
    }

    /**
     * 自动填充处理器，用于处理 createdAt 和 updatedAt 字段。
     */
    @Component
    public static class MyMetaObjectHandler implements MetaObjectHandler {
        private static final Logger log = LoggerFactory.getLogger(MyMetaObjectHandler.class);

        @Override
        public void insertFill(MetaObject metaObject) {
            log.debug("MyBatis-Plus MetaObjectHandler: Start insert fill ....");

            this.strictInsertFill(metaObject, "createdAt", OffsetDateTime::now, OffsetDateTime.class);
            this.strictInsertFill(metaObject, "updatedAt", OffsetDateTime::now, OffsetDateTime.class);
            this.strictInsertFill(metaObject, "createTime", OffsetDateTime::now, OffsetDateTime.class);
            this.strictInsertFill(metaObject, "updateTime", OffsetDateTime::now, OffsetDateTime.class);
        }

        @Override
        public void updateFill(MetaObject metaObject) {
            log.debug("MyBatis-Plus MetaObjectHandler: Start update fill ....");

            this.strictUpdateFill(metaObject, "updatedAt", OffsetDateTime::now, OffsetDateTime.class);
            this.strictUpdateFill(metaObject, "updateTime", OffsetDateTime::now, OffsetDateTime.class);
        }
    }
}
