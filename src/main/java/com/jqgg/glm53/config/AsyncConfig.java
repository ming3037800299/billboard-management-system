package com.jqgg.glm53.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * 异步任务配置：知识库向量化使用独立的小线程池，
 * 避免广告牌保存 / 应用启动被本地模型调用阻塞。
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "knowledgeExecutor")
    public Executor knowledgeExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("knowledge-");
        executor.initialize();
        return executor;
    }

    /** 流式问答使用独立线程池，避免长时间占用索引线程。 */
    @Bean(name = "qaExecutor")
    public Executor qaExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(8);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("qa-");
        executor.initialize();
        return executor;
    }
}
