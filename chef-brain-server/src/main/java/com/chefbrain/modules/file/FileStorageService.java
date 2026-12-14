package com.chefbrain.modules.file;

import io.minio.*; // (!!) 1. 导入 RemoveObjectArgs
import io.minio.errors.MinioException; // (!!) 2. 导入 MinioException
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URL; // (!!) 3. 导入 URL
import java.util.UUID;

/**
 * @author Anyang
 * @version 1.0.0
 * @date 2025/11/09 07:11:41
 * @description 文件上传服务
 */
@Slf4j
@Service
public class FileStorageService {

    @Autowired
    private MinioClient minioClient;

    @Value("${minio.bucket-name}")
    private String bucketName;

    @Value("${minio.base-url}")
    private String baseUrl;

    /**
     * (!!) Spring Boot 启动时，自动检查 Bucket 是否存在
     */
    @PostConstruct
    private void init() {
        try {
            boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            if (!found) {
                // 如果 Bucket 不存在，自动创建
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                log.info("MinIO Bucket '{}' 不存在，已自动创建。", bucketName);

                // 用 SDK 自动设置一个标准的 'Public Read' 策略
                String policyJson = """
                {
                  "Version": "2012-10-17",
                  "Statement": [
                    {
                      "Effect": "Allow",
                      "Principal": "*",
                      "Action": ["s3:GetObject"],
                      "Resource": ["arn:aws:s3:::%s/*"]
                    }
                  ]
                }
                """.formatted(bucketName);
                minioClient.setBucketPolicy(
                    SetBucketPolicyArgs.builder().bucket(bucketName).config(policyJson).build()
                );
                log.info("MinIO Bucket '{}' 已设置为公共可读 (Public Read)。", bucketName);

            } else {
                log.info("MinIO Bucket '{}' 已存在。", bucketName);
            }
        } catch (Exception e) {
            log.error("MinIO Bucket 检查或创建失败:", e);
            throw new RuntimeException("MinIO Bucket 检查或创建失败", e);
        }
    }

    /**
     * 上传文件到 MinIO
     * @param file 文件
     * @return 可访问的 URL
     * @throws Exception
     */
    public String uploadFile(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("文件不能为空");
        }

        // 1. 生成唯一文件名
        String originalFilename = file.getOriginalFilename();
        String fileExtension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String uniqueFilename = UUID.randomUUID().toString() + fileExtension;

        // 2. 获取文件流和类型
        InputStream inputStream = file.getInputStream();
        String contentType = file.getContentType();

        // 3. (核心) 执行上传
        minioClient.putObject(
                PutObjectArgs.builder()
                        .bucket(bucketName)
                        .object(uniqueFilename) // 文件名
                        .stream(inputStream, file.getSize(), -1) // 文件流
                        .contentType(contentType) // 文件类型
                        .build()
        );

        inputStream.close();

        // 4. 返回可访问的 URL
        return baseUrl + "/" + uniqueFilename;
    }

    /**
     * (!!) 4. 新增：从 MinIO 删除文件
     * @param fileUrl 文件的完整 URL
     */
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isEmpty()) {
            return;
        }

        try {
            // 1. 从 URL 中解析出 ObjectName (文件名)
            // e.g., http://localhost:9000/chef-brain/uuid-A.png -> uuid-A.png
            URL url = new URL(fileUrl);
            String path = url.getPath(); // /chef-brain/uuid-A.png
            String objectName = path.substring(bucketName.length() + 2); // 移除 /bucket/

            // 2. (核心) 执行删除
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );
            log.info("MinIO 文件删除成功: {}", objectName);
        } catch (Exception e) {
            // 吞掉异常，即使删除旧图片失败，也不应该阻止菜谱的更新
            log.error("MinIO 删除旧文件失败: {}. 错误: {}", fileUrl, e.getMessage());
        }
    }
}
