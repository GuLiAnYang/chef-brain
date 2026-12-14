package com.chefbrain;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * @author Anyang
 * @version 1.0.0
 * @date 2025/11/07 03:11:54
 * @description
 */
@EnableAsync
@SpringBootApplication
@MapperScan({
        "com.chefbrain.modules.user.mapper",
        "com.chefbrain.modules.recipe.mapper",
        "com.chefbrain.modules.profile.mapper",
        "com.chefbrain.modules.interaction.mapper",
        "com.chefbrain.modules.tools.mapper"
})
public class ChefBrainServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChefBrainServerApplication.class, args);
    }

}
