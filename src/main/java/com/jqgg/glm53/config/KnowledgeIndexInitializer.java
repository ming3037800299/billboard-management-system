package com.jqgg.glm53.config;

import com.jqgg.glm53.service.KnowledgeService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 应用启动后异步补齐广告牌知识库索引。
 * 本地 Ollama 未启动时只会记录错误状态，不影响系统正常启动与广告牌业务。
 */
@Component
public class KnowledgeIndexInitializer implements ApplicationRunner {

    private final KnowledgeService knowledgeService;

    public KnowledgeIndexInitializer(KnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    @Override
    public void run(ApplicationArguments args) {
        knowledgeService.indexAllMissingAsync();
    }
}
