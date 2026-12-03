package com.jqgg.glm53.controller;

import com.jqgg.glm53.dto.ApiResult;
import com.jqgg.glm53.dto.ContractVerifyVO;
import com.jqgg.glm53.service.ContractService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 公开合同验真：通过合同验真码查询合同要素，不返回文件与签署令牌。
 */
@RestController
@RequestMapping("/api/contracts")
public class ContractVerifyController {

    private final ContractService contractService;

    public ContractVerifyController(ContractService contractService) {
        this.contractService = contractService;
    }

    @GetMapping("/verify/{code}")
    public ApiResult<ContractVerifyVO> verify(@PathVariable String code) {
        return ApiResult.ok(contractService.verify(code));
    }
}
