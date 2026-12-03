package com.jqgg.glm53.service;

import com.jqgg.glm53.dto.BillboardImageMetaVO;
import com.jqgg.glm53.dto.BillboardVO;
import com.jqgg.glm53.entity.Billboard;
import com.jqgg.glm53.entity.BillboardImageCategory;
import com.jqgg.glm53.exception.BadRequestException;
import com.jqgg.glm53.exception.NotFoundException;
import com.jqgg.glm53.repository.BillboardRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 已保存广告牌的图片维护：对现有图片重新执行规则分类，低置信度图片可抽样调用视觉模型。
 * 不改变图片顺序、封面与原始文件名，只更新分类。
 */
@Service
public class BillboardImageOpsService {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private static final int VISION_BUDGET = 3;

    private final BillboardRepository billboardRepository;
    private final BillboardFieldService fieldService;
    private final FileStorageService fileStorageService;
    private final ImageClassificationService classificationService;
    private final ImageVisionClassifier visionClassifier;
    private final BillboardImageMetaService imageMetaService;

    public BillboardImageOpsService(BillboardRepository billboardRepository,
                                    BillboardFieldService fieldService,
                                    FileStorageService fileStorageService,
                                    ImageClassificationService classificationService,
                                    ImageVisionClassifier visionClassifier,
                                    BillboardImageMetaService imageMetaService) {
        this.billboardRepository = billboardRepository;
        this.fieldService = fieldService;
        this.fileStorageService = fileStorageService;
        this.classificationService = classificationService;
        this.visionClassifier = visionClassifier;
        this.imageMetaService = imageMetaService;
    }

    /** 批量重新识别广告牌图片分类。 */
    @Transactional
    public BillboardVO reclassify(Long billboardId) {
        Billboard billboard = billboardRepository.findById(billboardId)
                .orElseThrow(() -> new NotFoundException("广告牌不存在（ID=" + billboardId + "）"));
        List<String> images = BillboardVO.from(billboard).images();
        if (images.isEmpty()) {
            throw new BadRequestException("该广告牌暂无图片，无需重新识别");
        }
        List<BillboardImageMetaVO> current = BillboardImageMetaVO.parse(billboard.getImageMeta(), images);
        List<Map<String, Object>> submitted = new ArrayList<>(current.size());
        int budget = VISION_BUDGET;
        for (BillboardImageMetaVO meta : current) {
            BillboardImageCategory category = BillboardImageCategory.from(meta.category());
            byte[] bytes = fileStorageService.readUrl(meta.url());
            if (bytes != null) {
                String name = meta.name() == null || meta.name().isBlank()
                        ? baseName(meta.url()) : meta.name();
                ImageClassificationService.Result result = classificationService.classify(name, bytes);
                if (budget > 0 && visionClassifier != null && result.confidence() < 0.72) {
                    budget--;
                    var vision = visionClassifier.classify(name, bytes);
                    if (vision.isPresent()) {
                        category = vision.get().category();
                    } else {
                        category = result.category();
                    }
                } else {
                    category = result.category();
                }
            }
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("url", meta.url());
            row.put("category", category.name());
            row.put("cover", meta.cover());
            if (meta.name() != null) {
                row.put("name", meta.name());
            }
            submitted.add(row);
        }
        try {
            BillboardImageMetaService.Normalized normalized =
                    imageMetaService.normalize(MAPPER.writeValueAsString(submitted), images);
            billboard.setImageMeta(normalized.metaJson());
            Billboard saved = billboardRepository.save(billboard);
            return BillboardVO.from(saved, fieldService.readValues(saved.getId()));
        } catch (BadRequestException e) {
            throw e;
        } catch (Exception e) {
            throw new BadRequestException("图片重新识别失败，请稍后重试");
        }
    }

    private String baseName(String url) {
        if (url == null) {
            return "";
        }
        int slash = url.lastIndexOf('/');
        return slash >= 0 ? url.substring(slash + 1) : url;
    }
}
