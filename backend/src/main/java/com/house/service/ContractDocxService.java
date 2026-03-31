package com.house.service;

import com.house.dao.entity.Contract;

public interface ContractDocxService {
    byte[] generateDocx(Contract contract);
}

