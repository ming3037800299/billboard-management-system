package com.jqgg.glm53.config;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 应用自定义配置（application.yml 中 app.* 前缀）。
 * 敏感项（管理密码、地图 Key）均支持环境变量覆盖，便于部署时调整。
 */
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    /** 站点名称（展示于前台 / 后台顶栏） */
    private String siteName = "公路广告牌租赁定位系统";

    /** 上传图片存放目录（相对项目根目录） */
    private String uploadDir = "uploads";

    /** 合同、签章、签名等私有文件目录（不映射为静态资源，只能经鉴权接口读取） */
    private String contractDir = "uploads-private";

    private final Admin admin = new Admin();

    private final Map map = new Map();

    private final Rag rag = new Rag();

    private final DbMaintenance dbMaintenance = new DbMaintenance();

    /**
     * 把相对的上传 / 合同目录统一解析到应用根目录，
     * 这样从任意工作目录启动 jar 都不会把文件写到当前 shell 目录。
     */
    @PostConstruct
    void resolveRelativePaths() {
        this.uploadDir = AppPaths.resolvePath(this.uploadDir);
        this.contractDir = AppPaths.resolvePath(this.contractDir);
    }

    public String getSiteName() {
        return siteName;
    }

    public void setSiteName(String siteName) {
        this.siteName = siteName;
    }

    public String getUploadDir() {
        return uploadDir;
    }

    public void setUploadDir(String uploadDir) {
        this.uploadDir = uploadDir;
    }

    public String getContractDir() {
        return contractDir;
    }

    public void setContractDir(String contractDir) {
        this.contractDir = contractDir;
    }

    public Admin getAdmin() {
        return admin;
    }

    public Map getMap() {
        return map;
    }

    public Rag getRag() {
        return rag;
    }

    public DbMaintenance getDbMaintenance() {
        return dbMaintenance;
    }

    /** 后台管理配置 */
    public static class Admin {

        /** 后台管理密码（初版固定密码方案，无账号体系） */
        private String password = "admin123";

        /** 登录令牌有效期（小时），有效期内的请求会自动续期 */
        private int tokenTtlHours = 2;

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public int getTokenTtlHours() {
            return tokenTtlHours;
        }

        public void setTokenTtlHours(int tokenTtlHours) {
            this.tokenTtlHours = tokenTtlHours;
        }
    }

    /** 地图配置 */
    public static class Map {

        /** 腾讯位置服务 JavaScript API GL Key（浏览器端密钥） */
        private String ak = "";

        public String getAk() {
            return ak;
        }

        public void setAk(String ak) {
            this.ak = ak;
        }
    }

    /** 知识库 / RAG 配置 */
    public static class Rag {

        /** 是否启用知识库功能 */
        private boolean enabled = true;

        /** 启动后是否自动补齐缺失的广告牌索引 */
        private boolean autoIndex = true;

        /** 问答默认返回的参考广告牌数量 */
        private int topK = 5;

        /** 纯语义检索的最低余弦相似度；低于该值的资料不参与回答（0 表示不过滤） */
        private double minScore = 0.5;

        private final Embedding embedding = new Embedding();

        private final Llm llm = new Llm();

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public boolean isAutoIndex() {
            return autoIndex;
        }

        public void setAutoIndex(boolean autoIndex) {
            this.autoIndex = autoIndex;
        }

        public int getTopK() {
            return topK;
        }

        public void setTopK(int topK) {
            this.topK = topK;
        }

        public double getMinScore() {
            return minScore;
        }

        public void setMinScore(double minScore) {
            this.minScore = minScore;
        }

        public Embedding getEmbedding() {
            return embedding;
        }

        public Llm getLlm() {
            return llm;
        }
    }

    /** 本地向量模型配置（Ollama） */
    public static class Embedding {

        /** 本地向量服务地址（Ollama 或内置 Python 服务，接口兼容） */
        private String baseUrl = "http://127.0.0.1:11434";

        /** 向量模型名称 */
        private String model = "bge-m3";

        /** 连接超时（秒） */
        private int connectTimeoutSeconds = 3;

        /** 读取超时（秒），首次加载模型可能较慢 */
        private int timeoutSeconds = 60;

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public int getConnectTimeoutSeconds() {
            return connectTimeoutSeconds;
        }

        public void setConnectTimeoutSeconds(int connectTimeoutSeconds) {
            this.connectTimeoutSeconds = connectTimeoutSeconds;
        }

        public int getTimeoutSeconds() {
            return timeoutSeconds;
        }

        public void setTimeoutSeconds(int timeoutSeconds) {
            this.timeoutSeconds = timeoutSeconds;
        }
    }

    /** 云端问答模型配置（OpenAI 兼容接口） */
    public static class Llm {

        /** OpenAI 兼容接口根地址，如 DeepSeek / 百炼兼容模式 */
        private String baseUrl = "https://api.deepseek.com/v1";

        /** 对话模型名称 */
        private String model = "deepseek-chat";

        /** API Key；为空时只返回知识库检索结果，不生成自然语言答案 */
        private String apiKey = "";

        /** 单次回答最大 token 数；结构化结果较多时需要足够大，避免答案被截断 */
        private int maxTokens = 2000;

        /** 可切换的模型列表；为空时回退到上面的 model / max-tokens 配置 */
        private List<ModelProfile> models = new ArrayList<>();

        /** 连接超时（秒） */
        private int connectTimeoutSeconds = 5;

        /** 读取超时（秒） */
        private int timeoutSeconds = 60;

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public int getMaxTokens() {
            return maxTokens;
        }

        public void setMaxTokens(int maxTokens) {
            this.maxTokens = maxTokens;
        }

        public List<ModelProfile> getModels() {
            return models;
        }

        public void setModels(List<ModelProfile> models) {
            this.models = models;
        }

        public int getConnectTimeoutSeconds() {
            return connectTimeoutSeconds;
        }

        public void setConnectTimeoutSeconds(int connectTimeoutSeconds) {
            this.connectTimeoutSeconds = connectTimeoutSeconds;
        }

        public int getTimeoutSeconds() {
            return timeoutSeconds;
        }

        public void setTimeoutSeconds(int timeoutSeconds) {
            this.timeoutSeconds = timeoutSeconds;
        }

        /** 前台可切换的模型配置；base-url / api-key 沿用外层配置。 */
        public static class ModelProfile {

            /** 前端传回的稳定标识，如 deepseek-chat */
            private String id;

            /** 前端下拉框展示名称 */
            private String label;

            /** 实际发送给 OpenAI 兼容接口的 model 名称 */
            private String model;

            /** 覆盖外层 max-tokens；为空时使用外层配置 */
            private Integer maxTokens;

            /** 覆盖默认温度；为空时使用 0.2 */
            private Double temperature;

            public String getId() {
                return id;
            }

            public void setId(String id) {
                this.id = id;
            }

            public String getLabel() {
                return label;
            }

            public void setLabel(String label) {
                this.label = label;
            }

            public String getModel() {
                return model;
            }

            public void setModel(String model) {
                this.model = model;
            }

            public Integer getMaxTokens() {
                return maxTokens;
            }

            public void setMaxTokens(Integer maxTokens) {
                this.maxTokens = maxTokens;
            }

            public Double getTemperature() {
                return temperature;
            }

            public void setTemperature(Double temperature) {
                this.temperature = temperature;
            }
        }
    }

    /**
     * 数据库维护模块的独立连接配置。
     * 不填 username 时沿用应用主数据源（只能看到应用账号有权限的库）；
     * 配置具备跨库 SELECT / ALTER / SHOW DATABASES 权限的账号后，
     * 数据库维护页可以列出并管理服务器上的其他数据库。
     */
    public static class DbMaintenance {

        /** 是否启用独立维护连接 */
        private boolean enabled = true;

        /** 数据库地址；留空沿用 spring.datasource.url */
        private String url = "";

        /** 维护账号；留空沿用主数据源 */
        private String username = "";

        /** 维护账号密码 */
        private String password = "";

        public boolean isEnabled() {
            return enabled;
        }

        public void setEnabled(boolean enabled) {
            this.enabled = enabled;
        }

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }
}
