package com.auction.controller;

import com.auction.util.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.UUID;

@RestController
@RequestMapping("/file")
@Api(tags = "文件上传")
public class FileUploadController {

    @Value("${upload.path:uploads/}")
    private String uploadPath;

    @Value("${upload.url-prefix:/uploads/}")
    private String urlPrefix;

    @PostMapping("/upload")
    @ApiOperation("上传图片")
    public Result<?> upload(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return Result.error(400, "请选择文件");
        }

        // 校验文件类型
        String originalName = file.getOriginalFilename();
        String suffix = "";
        if (originalName != null && originalName.contains(".")) {
            suffix = originalName.substring(originalName.lastIndexOf(".")).toLowerCase();
        }
        if (!".jpg".equals(suffix) && !".jpeg".equals(suffix) && !".png".equals(suffix) && !".gif".equals(suffix) && !".webp".equals(suffix)) {
            return Result.error(400, "只支持 jpg/jpeg/png/gif/webp 格式");
        }

        // 校验文件大小（5MB）
        if (file.getSize() > 5 * 1024 * 1024) {
            return Result.error(400, "文件大小不能超过5MB");
        }

        // 生成唯一文件名
        String fileName = UUID.randomUUID().toString().replace("-", "") + suffix;

        // 确保上传目录存在（转为绝对路径）
        File dir = Paths.get(uploadPath).toAbsolutePath().toFile();
        if (!dir.exists()) {
            dir.mkdirs();
        }

        try {
            file.transferTo(new File(dir, fileName));
            String url = urlPrefix + fileName;
            return Result.success(url);
        } catch (IOException e) {
            return Result.error(500, "上传失败：" + e.getMessage());
        }
    }
}
