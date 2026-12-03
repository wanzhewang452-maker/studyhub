package com.studyhub.service;

import com.aliyun.sdk.service.oss2.OSSClient;
import com.aliyun.sdk.service.oss2.models.DeleteObjectRequest;
import com.aliyun.sdk.service.oss2.models.PutObjectRequest;
import com.aliyun.sdk.service.oss2.transport.BinaryData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import com.aliyun.sdk.service.oss2.PresignOptions;
import com.aliyun.sdk.service.oss2.models.GetObjectRequest;
import com.aliyun.sdk.service.oss2.models.PresignResult;
import java.time.Duration;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.UUID;
@Slf4j
@Service
public class OssService {
    private static final long MAX_FILE_SIZE =
            5L * 1024 * 1024;

    private final OSSClient ossClient;

    public OssService(OSSClient ossClient) {
        this.ossClient = ossClient;
        log.info("OssService 创建成功，OSSClient 已注入");
    }

    /**
     * 测试上传文本
     */
    public void uploadHelloText() {

        // 1. 指定 Bucket
        String bucket = "studyhub-files-dev-2026-831729-hk";

        // 2. 指定文件名称（Object Key）
        String key = "test/hello.txt";

        // 3. 准备文件内容
        String content = "Hello StudyHub!";

        // 4. 构建上传请求
        PutObjectRequest request = PutObjectRequest.newBuilder()
                .bucket(bucket)
                .key(key)
                .body(BinaryData.fromString(content))
                .build();

        // 5. 真正执行上传
        ossClient.putObject(request);

        log.info("OSS 文件上传成功，key={}", key);
    }

    public String uploadFile(MultipartFile file) throws IOException {

        // 1. 检查文件是否为空
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传文件不能为空");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException("文件不能超过5MB");
        }
        // 校验真实文件类型
        String extension = validateImageType(file);


        // 2. 生成唯一文件名
        String key = "test/" + UUID.randomUUID()+extension;

        // 3. 获取文件输入流
        try (InputStream inputStream = file.getInputStream()) {

            // 4. 构建上传请求
            PutObjectRequest request = PutObjectRequest.newBuilder()
                    .bucket("studyhub-files-dev-2026-831729-hk")
                    .key(key)
                    .body(BinaryData.fromStream(inputStream))
                    .build();

            // 5. 上传到 OSS
            ossClient.putObject(request);
        }

        log.info("文件上传成功，key={}", key);

        return key;
    }

    private String validateImageType(MultipartFile file) throws IOException {

        byte[] header;

        // 1. 读取文件头前8个字节
        try (InputStream inputStream = file.getInputStream()) {
            header = inputStream.readNBytes(8);
        }

        // 2. 判断是否为 PNG
        byte[] pngSignature = {
                (byte) 0x89, 0x50, 0x4E, 0x47,
                0x0D, 0x0A, 0x1A, 0x0A
        };

        boolean isPng = Arrays.equals(header, pngSignature);

        // 3. 判断是否为 JPG
        boolean isJpg = header.length >= 3
                && header[0] == (byte) 0xFF
                && header[1] == (byte) 0xD8
                && header[2] == (byte) 0xFF;

        // 4. 根据真实文件类型返回后缀
        if (isPng) {
            return ".png";
        }

        if (isJpg) {
            return ".jpg";
        }

        throw new IllegalArgumentException(
                "仅支持 JPG、PNG 格式的图片"
        );
    }
    public String generateDownloadUrl(String key) {

        // 1. 检查文件路径
        if (key == null || !key.startsWith("test/")) {
            throw new IllegalArgumentException("非法文件路径");
        }

        // 2. 构建下载请求
        GetObjectRequest request = GetObjectRequest.newBuilder()
                .bucket("studyhub-files-dev-2026-831729-hk")
                .key(key)
                .build();

        // 3. 设置有效期为15分钟
        PresignOptions options = PresignOptions.newBuilder()
                .expiration(Duration.ofMinutes(15))
                .build();

        // 4. 生成预签名 URL
        PresignResult result = ossClient.presign(request, options);

        // 5. 返回 URL
        return result.url();
    }
    public void deleteFile(String key) {

        if (key == null || !key.startsWith("test/")) {
            throw new IllegalArgumentException("非法文件路径");
        }

        DeleteObjectRequest request = DeleteObjectRequest.newBuilder()
                .bucket("studyhub-files-dev-2026-831729-hk")
                .key(key)
                .build();

        ossClient.deleteObject(request);

        log.info("OSS 文件删除成功，key={}", key);
    }
}