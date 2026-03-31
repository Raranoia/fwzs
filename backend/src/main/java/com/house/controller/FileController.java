package com.house.controller;

import com.house.common.exception.BusinessException;
import com.house.common.response.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/files")
@Slf4j
public class FileController {

    @Value("${file.upload-dir:files}")
    private String uploadDir;

    @PostMapping("/upload/house")
    public ApiResponse<String> uploadHouseImage(@RequestParam("file") MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new BusinessException("请选择文件");
        }
        String ext = getExtension(file.getOriginalFilename());
        if (ext == null || !isImageExt(ext)) {
            throw new BusinessException("仅支持图片格式：jpg、jpeg、png、gif、webp");
        }
        // 注意：transferTo 在 Servlet 容器下使用相对路径会写到 Tomcat 临时目录，且不会自动创建父目录
        // 这里强制使用绝对路径，避免出现 FileNotFoundException（找不到指定的路径）
        Path dir = Paths.get(uploadDir).toAbsolutePath().resolve("houses");
        Files.createDirectories(dir);
        String fileName = UUID.randomUUID().toString() + "." + ext;
        Path target = dir.resolve(fileName);
        file.transferTo(target.toFile());
        return ApiResponse.success("/files/houses/" + fileName);
    }

    @PostMapping("/upload/house/batch")
    public ApiResponse<List<String>> uploadHouseImages(@RequestParam("files") MultipartFile[] files) throws IOException {
        List<String> urls = new ArrayList<>();
        for (MultipartFile file : files) {
            if (file.isEmpty()) continue;
            String ext = getExtension(file.getOriginalFilename());
            if (ext == null || !isImageExt(ext)) continue;
            Path dir = Paths.get(uploadDir).toAbsolutePath().resolve("houses");
            Files.createDirectories(dir);
            String fileName = UUID.randomUUID().toString() + "." + ext;
            Path target = dir.resolve(fileName);
            file.transferTo(target.toFile());
            urls.add("/files/houses/" + fileName);
        }
        return ApiResponse.success(urls);
    }

    private String getExtension(String name) {
        if (name == null || !name.contains(".")) return null;
        return name.substring(name.lastIndexOf('.') + 1).toLowerCase();
    }

    private boolean isImageExt(String ext) {
        return "jpg".equals(ext) || "jpeg".equals(ext) || "png".equals(ext) || "gif".equals(ext) || "webp".equals(ext);
    }
}
