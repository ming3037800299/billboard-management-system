package com.jqgg.glm53.config;

import com.jqgg.glm53.service.BillboardFieldService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 应用启动后补齐数据库维护的内置子模块（数据库检索 / 表结构 / 广告牌字段 / 广告牌属性）。
 * 若 SQL 迁移尚未执行，只记录警告，不影响系统其他功能。
 */
@Component
public class DatabaseMaintenanceInitializer implements ApplicationRunner {

    private final BillboardFieldService billboardFieldService;

    public DatabaseMaintenanceInitializer(BillboardFieldService billboardFieldService) {
        this.billboardFieldService = billboardFieldService;
    }

    @Override
    public void run(ApplicationArguments args) {
        billboardFieldService.ensureBuiltinModules();
    }
}
