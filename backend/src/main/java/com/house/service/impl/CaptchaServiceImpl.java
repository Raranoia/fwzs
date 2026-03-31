package com.house.service.impl;

import com.house.service.CaptchaService;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CaptchaServiceImpl implements CaptchaService {

    private static final long EXPIRE_MS = 5 * 60 * 1000L;
    private final ConcurrentHashMap<String, CaptchaEntry> store = new ConcurrentHashMap<>();

    @Override
    public Map<String, String> generate() {
        String id = java.util.UUID.randomUUID().toString();
        String code = RandomStringUtils.randomAlphanumeric(4).toUpperCase();
        store.put(id, new CaptchaEntry(code, System.currentTimeMillis() + EXPIRE_MS));
        return Map.of("captchaId", id, "code", code);
    }

    @Override
    public boolean validate(String id, String code) {
        if (id == null || code == null) return false;
        CaptchaEntry entry = store.remove(id);
        if (entry == null) return false;
        if (System.currentTimeMillis() > entry.expireAt) return false;
        return entry.code.equalsIgnoreCase(code);
    }

    @Data
    @AllArgsConstructor
    private static class CaptchaEntry {
        private String code;
        private long expireAt;
    }
}

