package com.jqgg.glm53.service;

import com.jqgg.glm53.entity.BillboardImageCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.Locale;
import java.util.Optional;

/**
 * 视觉模型辅助分类。
 *
 * <p>只对规则置信度偏低的图片做抽样调用（每次导入最多 3 张），
 * 未配置云端问答模型、模型不支持图片或调用失败时自动跳过，
 * 由本地规则结果兜底，不影响压缩包导入。</p>
 */
@Service
public class ImageVisionClassifier {

    private static final Logger log = LoggerFactory.getLogger(ImageVisionClassifier.class);

    /** 超过 4MB 的图片不发送给云端，避免请求体过大 */
    private static final long MAX_VISION_BYTES = 4L * 1024 * 1024;

    private static final String SYSTEM_PROMPT = """
            你是广告牌素材分类助手。请判断图片属于以下三类之一：
            PROMO（宣传图：海报、主视觉、广告画面等设计稿）
            REAL_PHOTO（实景照片：现场实拍、航拍、点位照片）
            DESIGN_DRAWING（设计图纸：平面图、效果图、施工图）
            只输出一个英文分类值，不要输出解释、标点或其他文字。
            """;

    private final ChatCompletionService chatService;

    public ImageVisionClassifier(ChatCompletionService chatService) {
        this.chatService = chatService;
    }

    /** 视觉模型分类结果（尺寸等基础信息仍沿用本地规则结果）。 */
    public record VisionResult(BillboardImageCategory category, double confidence, String reason) {
    }

    /** 判断当前是否具备视觉模型调用条件。 */
    public boolean available() {
        return chatService.isConfigured();
    }

    /**
     * 调用视觉模型判断分类；不可用或失败时返回 empty，调用方继续使用本地规则结果。
     */
    public Optional<VisionResult> classify(String filename, byte[] bytes) {
        if (bytes == null || bytes.length == 0 || bytes.length > MAX_VISION_BYTES || !chatService.isConfigured()) {
            return Optional.empty();
        }
        String format = ImageClassificationService.detectFormat(bytes);
        if (format == null) {
            return Optional.empty();
        }
        String mime = switch (format) {
            case "png" -> "image/png";
            case "gif" -> "image/gif";
            case "bmp" -> "image/bmp";
            case "webp" -> "image/webp";
            default -> "image/jpeg";
        };
        String dataUrl = "data:" + mime + ";base64," + Base64.getEncoder().encodeToString(bytes);
        String prompt = "文件名：" + (filename == null ? "未知" : filename)
                + "。请判断这张广告牌素材属于哪一类。";
        StringBuilder answer = new StringBuilder();
        try {
            boolean completed = chatService.streamVision(SYSTEM_PROMPT, prompt, dataUrl,
                    chatService.defaultModel(), delta -> {
                        answer.append(delta);
                        return true;
                    });
            if (!completed) {
                return Optional.empty();
            }
            BillboardImageCategory category = parseCategory(answer.toString());
            if (category == null) {
                return Optional.empty();
            }
            return Optional.of(new VisionResult(category, 0.92, "视觉模型辅助判断为" + category.label()));
        } catch (Exception e) {
            log.debug("视觉模型分类跳过：{}", e.getMessage());
            return Optional.empty();
        }
    }

    /** 从模型输出中解析分类值，兼容模型附带少量说明文字的情况。 */
    static BillboardImageCategory parseCategory(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String normalized = text.toUpperCase(Locale.ROOT);
        if (normalized.contains("DESIGN_DRAWING") || normalized.contains("设计图纸") || normalized.contains("图纸")) {
            return BillboardImageCategory.DESIGN_DRAWING;
        }
        if (normalized.contains("REAL_PHOTO") || normalized.contains("实景") || normalized.contains("现场")) {
            return BillboardImageCategory.REAL_PHOTO;
        }
        if (normalized.contains("PROMO") || normalized.contains("宣传") || normalized.contains("海报")) {
            return BillboardImageCategory.PROMO;
        }
        return null;
    }
}
