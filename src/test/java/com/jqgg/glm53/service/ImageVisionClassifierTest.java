package com.jqgg.glm53.service;

import com.jqgg.glm53.entity.BillboardImageCategory;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 视觉模型输出解析测试（不发起真实模型调用）。
 */
class ImageVisionClassifierTest {

    @Test
    void 解析英文枚举() {
        assertThat(ImageVisionClassifier.parseCategory("PROMO")).isEqualTo(BillboardImageCategory.PROMO);
        assertThat(ImageVisionClassifier.parseCategory("REAL_PHOTO"))
                .isEqualTo(BillboardImageCategory.REAL_PHOTO);
        assertThat(ImageVisionClassifier.parseCategory("DESIGN_DRAWING"))
                .isEqualTo(BillboardImageCategory.DESIGN_DRAWING);
    }

    @Test
    void 解析中文标签和附带说明() {
        assertThat(ImageVisionClassifier.parseCategory("这张是宣传图")).isEqualTo(BillboardImageCategory.PROMO);
        assertThat(ImageVisionClassifier.parseCategory("分类：实景照片"))
                .isEqualTo(BillboardImageCategory.REAL_PHOTO);
        assertThat(ImageVisionClassifier.parseCategory("结果：设计图纸"))
                .isEqualTo(BillboardImageCategory.DESIGN_DRAWING);
    }

    @Test
    void 无法识别时返回空() {
        assertThat(ImageVisionClassifier.parseCategory("无法判断")).isNull();
        assertThat(ImageVisionClassifier.parseCategory("")).isNull();
    }
}
