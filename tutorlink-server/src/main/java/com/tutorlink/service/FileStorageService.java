package com.tutorlink.service;

import com.tutorlink.common.BizException;
import io.minio.BucketExistsArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * 文件存储服务（MinIO）：按「业务目录/年月/uuid.扩展名」组织对象，返回可公开访问的 URL
 */
@Service
public class FileStorageService {

    /** 允许的业务目录，防止外部传入任意路径 */
    private static final Set<String> ALLOWED_DIRS = Set.of("homework", "cover", "avatar", "common");

    /** 允许的文件扩展名（图片 + 常见文档） */
    private static final Set<String> ALLOWED_EXTS = Set.of(
            "jpg", "jpeg", "png", "gif", "webp", "bmp", "pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt");

    @Resource
    private MinioClient minioClient;

    @Value("${minio.endpoint}")
    private String endpoint;

    @Value("${minio.bucket}")
    private String bucket;

    /** bucket 是否已确认存在（懒检查，避免 MinIO 未启动时影响应用启动） */
    private volatile boolean bucketReady = false;

    /**
     * 上传文件，返回公开访问 URL
     *
     * @param file 上传的文件
     * @param dir  业务目录（homework/cover/avatar/common）
     */
    public String upload(MultipartFile file, String dir) {
        if (file == null || file.isEmpty()) {
            throw new BizException("请选择要上传的文件");
        }
        String safeDir = ALLOWED_DIRS.contains(dir) ? dir : "common";
        String ext = extOf(file.getOriginalFilename());
        if (!ALLOWED_EXTS.contains(ext)) {
            throw new BizException("不支持的文件类型：" + ext);
        }
        String objectName = safeDir + "/" + LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM"))
                + "/" + UUID.randomUUID().toString().replace("-", "") + "." + ext;
        try (InputStream in = file.getInputStream()) {
            ensureBucket();
            minioClient.putObject(PutObjectArgs.builder()
                    .bucket(bucket)
                    .object(objectName)
                    .stream(in, file.getSize(), -1)
                    .contentType(StringUtils.hasText(file.getContentType())
                            ? file.getContentType() : "application/octet-stream")
                    .build());
        } catch (Exception e) {
            throw new BizException("文件上传失败，请确认 MinIO 服务已启动");
        }
        return endpoint + "/" + bucket + "/" + objectName;
    }

    /** 确认 bucket 存在，不存在则创建（幂等） */
    private void ensureBucket() throws Exception {
        if (bucketReady) {
            return;
        }
        synchronized (this) {
            if (bucketReady) {
                return;
            }
            if (!minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucket).build())) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucket).build());
            }
            bucketReady = true;
        }
    }

    private String extOf(String filename) {
        if (!StringUtils.hasText(filename) || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    }
}
