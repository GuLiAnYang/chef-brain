package com.chefbrain.modules.file;

import com.chefbrain.common.domain.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RestController
@RequestMapping("/api/v1/files")
public class FileController {

    @Autowired
    private FileStorageService fileStorageService;

    /**
     * 文件上传接口
     * 仅限 ADMIN 访问
     * @param file 前端上传的 'file'
     * @return 包含可访问 URL 的 R 对象
     */
    @PostMapping("/upload")
    @PreAuthorize("hasRole('ADMIN')")
    public R<String> uploadImage(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return R.badRequest("上传失败：文件为空");
        }

        try {
            String fileUrl = fileStorageService.uploadFile(file);
            log.info("文件上传成功, 访问 URL: {}", fileUrl);
            return R.success("上传成功", fileUrl);

        } catch (Exception e) {
            log.error("文件上传失败:", e);
            return R.internalError("文件上传失败：" + e.getMessage());
        }
    }
}
