package com.example.ecommerce.controller;

import com.example.ecommerce.common.Result;
import com.example.ecommerce.config.UploadPathResolver;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/upload")
public class FileController {
    @Autowired private UploadPathResolver uploadPathResolver;

    @PostMapping("/image")
    public Result<String> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) return Result.error("文件为空");

        try {
            // 1. 获取项目根目录，并在其下创建 uploads 文件夹
            File uploadDir = uploadPathResolver.resolve().toFile();
            if (!uploadDir.exists()) uploadDir.mkdirs();

            // 2. 生成新文件名（防止重名）
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            String newFileName = UUID.randomUUID().toString() + extension;

            // 3. 保存文件到本地
            File dest = new File(uploadDir, newFileName);
            file.transferTo(dest);

            // 4. 返回可访问的相对路径
            return Result.success("/uploads/" + newFileName);
        } catch (IOException e) {
            e.printStackTrace();
            return Result.error("上传失败：" + e.getMessage());
        }
    }
}
