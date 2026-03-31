package com.house.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.house.common.response.ApiResponse;
import com.house.dao.entity.Contract;
import com.house.service.ContractDocxService;
import com.house.service.ContractService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/contracts")
@RequiredArgsConstructor
public class ContractController {

    private final ContractService contractService;
    private final ContractDocxService contractDocxService;

    /**
     * 生成合同：主要由订单服务内部调用，正常业务不直接开放给前端使用
     */
    @PostMapping
    public ApiResponse<Long> generate(@RequestParam Long orderId,
                                      @RequestParam Long landlordId,
                                      @RequestParam Long tenantId) {
        Long id = contractService.generateContract(orderId, landlordId, tenantId);
        return ApiResponse.success(id);
    }

    @PostMapping("/{id}/sign")
    public ApiResponse<Void> sign(@PathVariable Long id,
                                  @RequestParam boolean isLandlord,
                                  HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        contractService.signContract(id, userId, isLandlord);
        return ApiResponse.success();
    }

    @GetMapping("/my")
    public ApiResponse<IPage<Contract>> myContracts(@RequestParam(defaultValue = "1") int pageNo,
                                                    @RequestParam(defaultValue = "10") int pageSize,
                                                    HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        IPage<Contract> page = contractService.listUserContracts(userId, pageNo, pageSize);
        return ApiResponse.success(page);
    }

    @GetMapping("/{id}")
    public ApiResponse<Contract> detail(@PathVariable Long id,
                                        HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        Contract contract = contractService.getContractDetail(id, userId);
        return ApiResponse.success(contract);
    }

    @GetMapping("/{id}/docx")
    public ResponseEntity<byte[]> downloadDocx(@PathVariable Long id, HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        Contract contract = contractService.getContractDetail(id, userId);
        byte[] bytes = contractDocxService.generateDocx(contract);

        String fileName = (contract.getContractNo() == null ? "contract" : contract.getContractNo()) + ".docx";
        String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename*=UTF-8''" + encoded)
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"))
                .body(bytes);
    }

    @PutMapping("/{id}")
    public ApiResponse<Void> edit(@PathVariable Long id,
                                  @RequestBody Contract body,
                                  HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        contractService.editContract(id, userId, body);
        return ApiResponse.success();
    }

    @PostMapping("/{id}/confirm")
    public ApiResponse<Void> confirm(@PathVariable Long id,
                                     HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        contractService.confirmContract(id, userId);
        return ApiResponse.success();
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<Void> cancel(@PathVariable Long id,
                                    HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        contractService.cancelContract(id, userId);
        return ApiResponse.success();
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id,
                                    HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("currentUserId");
        contractService.deleteContract(id, userId);
        return ApiResponse.success();
    }
}

