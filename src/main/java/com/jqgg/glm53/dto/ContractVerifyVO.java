package com.jqgg.glm53.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 公开合同验真结果。只返回合同要素，不包含文件路径、签署令牌或联系方式。
 */
public record ContractVerifyVO(
        boolean valid,
        String message,
        String contractNo,
        String status,
        String statusLabel,
        String billboardName,
        String billboardCode,
        String tenantName,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal totalAmount,
        String signerName,
        LocalDateTime signedAt,
        LocalDateTime updatedAt) {
}
