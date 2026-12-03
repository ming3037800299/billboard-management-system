package com.jqgg.glm53.config;

import com.jqgg.glm53.entity.ApiConfig;
import com.jqgg.glm53.entity.ApiType;
import com.jqgg.glm53.repository.ApiConfigRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 首次启动时把 application.yml 中的接口配置同步到 api_config 表，
 * 让后台「API 管理」开箱即可看到并维护现有线路。
 *
 * <p>只在表完全为空时执行一次；已有配置不会被覆盖。设置
 * app.api.seed-defaults=false 可关闭。api_config 表不存在时只提示、不阻断启动。</p>
 */
@Component
public class ApiConfigInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ApiConfigInitializer.class);

    private final ApiConfigRepository repository;
    private final AppProperties appProperties;
    private final boolean seedDefaults;

    public ApiConfigInitializer(ApiConfigRepository repository,
                                AppProperties appProperties,
                                @Value("${app.api.seed-defaults:true}") boolean seedDefaults) {
        this.repository = repository;
        this.appProperties = appProperties;
        this.seedDefaults = seedDefaults;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!seedDefaults) {
            return;
        }
        try {
            if (repository.count() > 0) {
                return;
            }
            List<ApiConfig> seeds = buildSeeds();
            if (!seeds.isEmpty()) {
                repository.saveAll(seeds);
                log.info("已初始化 {} 条 API 配置，可在后台「API 管理」中维护", seeds.size());
            }
        } catch (DataAccessException e) {
            log.warn("api_config 表不存在，已跳过 API 配置初始化；"
                    + "请重新执行 sql/init.sql 创建该表（{}）", e.getMessage());
        }
    }

    private List<ApiConfig> buildSeeds() {
        List<ApiConfig> seeds = new ArrayList<>();
        seeds.add(embeddingSeed());
        seeds.addAll(llmSeeds());
        seeds.add(mapSeed());
        return seeds;
    }

    private ApiConfig embeddingSeed() {
        AppProperties.Embedding embedding = appProperties.getRag().getEmbedding();
        ApiConfig config = new ApiConfig();
        config.setName(truncate("本地向量模型（" + embedding.getModel() + "）", 100));
        config.setType(ApiType.EMBEDDING);
        config.setProvider("OLLAMA");
        config.setBaseUrl(trimTrailingSlash(embedding.getBaseUrl()));
        config.setModel(embedding.getModel());
        config.setTimeoutSeconds(embedding.getTimeoutSeconds());
        config.setEnabled(true);
        config.setPreferred(true);
        config.setRemark("来自 application.yml，可在本页修改地址或切换为 OpenAI 兼容向量接口");
        return config;
    }

    private List<ApiConfig> llmSeeds() {
        AppProperties.Llm llm = appProperties.getRag().getLlm();
        List<AppProperties.Llm.ModelProfile> profiles = llm.getModels();
        List<ApiConfig> seeds = new ArrayList<>();
        if (profiles == null || profiles.isEmpty()) {
            ApiConfig config = baseLlmConfig(llm);
            config.setName(truncate("云端问答模型（" + llm.getModel() + "）", 100));
            config.setModel(llm.getModel());
            config.setPreferred(true);
            seeds.add(config);
            return seeds;
        }

        boolean preferredAssigned = false;
        for (AppProperties.Llm.ModelProfile profile : profiles) {
            String model = profile.getModel() != null && !profile.getModel().isBlank()
                    ? profile.getModel() : llm.getModel();
            String label = profile.getLabel() != null && !profile.getLabel().isBlank()
                    ? profile.getLabel() : model;
            ApiConfig config = baseLlmConfig(llm);
            config.setName(truncate(label, 100));
            config.setModel(model);
            if (profile.getMaxTokens() != null && profile.getMaxTokens() > 0) {
                config.setMaxTokens(profile.getMaxTokens());
            }
            if (profile.getTemperature() != null) {
                config.setTemperature(profile.getTemperature());
            }
            boolean isDefault = !preferredAssigned
                    && (equalsIgnoreCase(profile.getId(), llm.getModel())
                    || equalsIgnoreCase(model, llm.getModel()));
            if (isDefault) {
                config.setPreferred(true);
                preferredAssigned = true;
            }
            seeds.add(config);
        }
        if (!preferredAssigned && !seeds.isEmpty()) {
            seeds.get(0).setPreferred(true);
        }
        return seeds;
    }

    private ApiConfig baseLlmConfig(AppProperties.Llm llm) {
        ApiConfig config = new ApiConfig();
        config.setType(ApiType.LLM);
        config.setProvider("OPENAI");
        config.setBaseUrl(trimTrailingSlash(llm.getBaseUrl()));
        config.setApiKey(llm.getApiKey());
        config.setMaxTokens(llm.getMaxTokens());
        config.setTemperature(0.2);
        config.setTimeoutSeconds(llm.getTimeoutSeconds());
        config.setEnabled(true);
        config.setRemark("来自 application.yml，可在本页修改 Key、地址与模型");
        return config;
    }

    private ApiConfig mapSeed() {
        ApiConfig config = new ApiConfig();
        config.setName("腾讯位置服务");
        config.setType(ApiType.MAP);
        config.setProvider("TENCENT");
        config.setBaseUrl("https://apis.map.qq.com");
        config.setApiKey(appProperties.getMap().getAk());
        config.setTimeoutSeconds(5);
        config.setEnabled(true);
        config.setPreferred(true);
        config.setRemark("腾讯位置服务 JavaScript API GL Key（AK），修改后前台刷新即可生效");
        return config;
    }

    private boolean equalsIgnoreCase(String a, String b) {
        return a != null && b != null && a.equalsIgnoreCase(b);
    }

    private String trimTrailingSlash(String url) {
        if (url == null || url.isBlank()) {
            return null;
        }
        return url.replaceAll("/+$", "");
    }

    private String truncate(String value, int max) {
        if (value == null) {
            return "";
        }
        return value.length() <= max ? value : value.substring(0, max);
    }
}
