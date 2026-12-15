package com.compus.compusplatform.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.Map;
import java.util.UUID;
import java.util.*;

@RestController
@RequestMapping("/api/upload")
public class FileUploadController {

    private static final Logger log = LoggerFactory.getLogger(FileUploadController.class);
    private static final String BASE = new File("").getAbsolutePath().replace("\\", "/").replaceFirst("/backend$", "") + "/frontend/public/images/";

    @PostMapping
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file,
                                              @RequestParam(defaultValue = "default") String category,
                                              @RequestParam(required = false) String oldUrl) {
        try {
            File dirFile = new File(BASE + category + "/");
            if (!dirFile.exists()) dirFile.mkdirs();

            // 删除旧图片
            if (oldUrl != null && !oldUrl.isEmpty() && !"null".equals(oldUrl) && oldUrl.startsWith("/images/")) {
                File oldFile = new File(BASE + oldUrl.substring(8));
                log.info("Deleting old image: {} -> exists={}", oldFile.getAbsolutePath(), oldFile.exists());
                if (oldFile.exists()) {
                    boolean deleted = oldFile.delete();
                    log.info("Deleted: {}", deleted);
                }
            } else {
                log.info("No oldUrl to delete: oldUrl='{}'", oldUrl);
            }

            String original = file.getOriginalFilename();
            String ext = "";
            if (original != null && original.contains("."))
                ext = original.substring(original.lastIndexOf("."));
            String name = UUID.randomUUID().toString().substring(0, 8) + ext;
            file.transferTo(new File(dirFile, name));

            String url = "/images/" + category + "/" + name;
            log.info("Uploaded: {} -> {}", original, url);
            Map<String, String> result = new HashMap<>();
            result.put("url", url);
            result.put("name", name);
            return Result.ok(result);
        } catch (Exception e) {
            log.error("Upload failed", e);
            return Result.fail("上传失败: " + e.getMessage());
        }
    }
}

