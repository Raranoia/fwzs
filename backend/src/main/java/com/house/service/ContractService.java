package com.house.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.house.dao.entity.Contract;

public interface ContractService {

    Long generateContract(Long orderId, Long landlordId, Long tenantId);

    void signContract(Long contractId, Long userId, boolean isLandlord);

    IPage<Contract> listUserContracts(Long userId, int pageNo, int pageSize);

    /**
     * 获取合同详情（包含可编辑字段）
     */
    Contract getContractDetail(Long contractId, Long userId);

    /**
     * 当前用户编辑合同允许修改的字段
     */
    void editContract(Long contractId, Long userId, Contract edited);

    /**
     * 确认合同（双方均已编辑后，变更为已完成并联动订单/房源）
     */
    void confirmContract(Long contractId, Long userId);

    /**
     * 取消合同（除已完成外）
     */
    void cancelContract(Long contractId, Long userId);

    /**
     * 删除已终止的合同及其订单
     */
    void deleteContract(Long contractId, Long userId);
}

