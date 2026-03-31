package com.house.common.constant;

public interface ContractStatus {

    /**
     * 草稿
     */
    int DRAFT = 0;
    /**
     * 待签署（双方均已编辑，可确认）
     */
    int PENDING_SIGN = 1;
    /**
     * 已完成
     */
    int COMPLETED = 2;
    /**
     * 已终止
     */
    int TERMINATED = 3;
}

