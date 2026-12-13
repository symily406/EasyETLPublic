package com.easy.etl.store.s3;

import com.easy.etl.store.IStoreClient;
import org.apache.commons.lang3.StringUtils;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.ResponseInputStream;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * 通用 S3 兼容存储客户端
 * 不绑定任何存储标识，适用于任意 S3 兼容后端
 */
public class S3StoreClient implements IStoreClient {

    private final S3Client s3;

    public S3StoreClient(String endpoint, String accessKey, String secretKey) {
        this.s3 = buildClient(endpoint, accessKey, secretKey);
    }

    // ==================== 客户端构建 ====================

    private S3Client buildClient(String endpoint, String ak, String sk) {
        endpoint = StringUtils.removeEnd(endpoint, "/");
        var builder = S3Client.builder()
                .endpointOverride(URI.create(endpoint))
                .region(Region.US_EAST_1)
                .credentialsProvider(
                        StaticCredentialsProvider.create(
                                AwsBasicCredentials.create(ak, sk)
                        )
                )
                .forcePathStyle(true);

        // 可选：限制单次 API 调用耗时，避免服务端异常时无限挂起。
        // 未配置时保持 SDK 默认行为，不影响大文件上传。
        Duration callTimeout = readDuration("easyetl.s3.apiCallTimeoutSeconds", "EASYETL_S3_API_CALL_TIMEOUT_SECONDS");
        Duration attemptTimeout = readDuration("easyetl.s3.apiCallAttemptTimeoutSeconds", "EASYETL_S3_API_ATTEMPT_TIMEOUT_SECONDS");
        if (callTimeout != null || attemptTimeout != null) {
            builder.overrideConfiguration(c -> {
                if (callTimeout != null) {
                    c.apiCallTimeout(callTimeout);
                }
                if (attemptTimeout != null) {
                    c.apiCallAttemptTimeout(attemptTimeout);
                }
            });
        }
        return builder.build();
    }

    private static Duration readDuration(String property, String env) {
        String raw = System.getProperty(property);
        if (StringUtils.isBlank(raw)) {
            raw = System.getenv(env);
        }
        if (StringUtils.isBlank(raw)) {
            return null;
        }
        try {
            long seconds = Long.parseLong(raw.trim());
            return seconds > 0 ? Duration.ofSeconds(seconds) : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    // ==================== Bucket 操作 ====================

    @Override
    public boolean exists(String bucketName) {
        String bucket = normalizeBucket(bucketName);
        try {
            s3.headBucket(HeadBucketRequest.builder().bucket(bucket).build());
            return true;
        } catch (NoSuchBucketException e) {
            return false;
        } catch (S3Exception e) {
            return e.statusCode() == 403;
        }
    }

    /**
     * 判断 savepoint 是否完整（_metadata 存在）。
     * 传目录全路径即可，方法内部自动拼 /_metadata。
     */
    public  boolean savepointExists(String fullPath) {
        String p = fullPath.trim();
        String metaPath = p.endsWith("/") ? p + "_metadata" : p + "/_metadata";
        String[] bp = parseS3(metaPath);
        try  {
            s3.headObject(HeadObjectRequest.builder()
                    .bucket(bp[0]).key(bp[1]).build());
            return true;
        } catch (S3Exception e) {
            if (e.statusCode() == 404
                    || "NoSuchKey".equals(e.awsErrorDetails().errorCode())) {
                return false;
            }
            throw e;
        }
    }
    private  String[] parseS3(String fullPath) {
        String p = fullPath.replaceFirst("^(s3a|s3)://", "");
        int slash = p.indexOf('/');
        if (slash < 0) throw new IllegalArgumentException("路径缺少 key: " + fullPath);
        return new String[]{p.substring(0, slash), p.substring(slash + 1)};
    }

    @Override
    public void mkBucket(String bucketName) {
        String bucket = normalizeBucket(bucketName);
        try {
            s3.createBucket(CreateBucketRequest.builder()
                    .bucket(bucket)
                    .build());
        } catch (BucketAlreadyExistsException | BucketAlreadyOwnedByYouException e) {
            // already exists, ignore
        }
    }

    public boolean bucketExists(String bucketName) {
        return exists(bucketName);
    }

    public void createBucket(String bucketName) {
        mkBucket(bucketName);
    }

    // ==================== 文件上传 ====================

    @Override
    public void uploadFile(String bucketName, String objectKey,
                           String localFilePath, boolean overwrite) {
        String bucket = normalizeBucket(bucketName);
        String key = normalizeKey(objectKey);

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();

        try {
            s3.putObject(request, Paths.get(localFilePath));
        } catch (SdkException e) {
            throw putError(bucket, key, e);
        }
    }

    @Override
    public void uploadFile(String bucketName, String objectKey,
                           InputStream inputStream, long fileLength, boolean overwrite) {
        String bucket = normalizeBucket(bucketName);
        String key = normalizeKey(objectKey);

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();

        try {
            s3.putObject(request, RequestBody.fromInputStream(inputStream, fileLength));
        } catch (SdkException e) {
            throw putError(bucket, key, e);
        }
    }

    @Override
    public String uploadContent(String bucketName, String objectKey,
                                String content, boolean overwrite) {
        String bucket = normalizeBucket(bucketName);
        String key = normalizeKey(objectKey);
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);

        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType("text/plain; charset=utf-8")
                .contentLength((long) bytes.length)
                .build();

        try {
            s3.putObject(request, RequestBody.fromBytes(bytes));
        } catch (SdkException e) {
            throw putError(bucket, key, e);
        }
        return key;
    }

    /**
     * 包装 S3 异常，输出定位服务端问题必需的信息（状态码、RequestId）
     */
    private IllegalStateException putError(String bucket, String key, SdkException e) {
        StringBuilder msg = new StringBuilder(String.format(
                "S3 上传失败: bucket=%s, key=%s", bucket, key));
        if (e instanceof S3Exception) {
            S3Exception se = (S3Exception) e;
            String errorCode = se.awsErrorDetails() == null ? null : se.awsErrorDetails().errorCode();
            msg.append(", status=").append(se.statusCode())
                    .append(", requestId=").append(se.requestId())
                    .append(", errorCode=").append(errorCode);
        }
        msg.append(", ").append(e.getMessage());

        String detail = e.getMessage() == null ? "" : e.getMessage().toLowerCase(Locale.ROOT);
        if (e instanceof SdkClientException
                || detail.contains("timeout") || detail.contains("timed out")) {
            msg.append(" [疑似上传卡住/超时]");
        }
        return new IllegalStateException(msg.toString(), e);
    }

    // ==================== 文件下载 ====================

    @Override
    public InputStream downloadFile(String bucketName, String objectKey) {
        String bucket = normalizeBucket(bucketName);
        String key = normalizeKey(objectKey);

        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();

        return s3.getObject(request);
    }

    @Override
    public void downloadFile(String bucketName, String objectKey, String localFilePath) {
        String bucket = normalizeBucket(bucketName);
        String key = normalizeKey(objectKey);

        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();

        s3.getObject(request, Paths.get(localFilePath));
    }

    @Override
    public String getFileContent(String bucketName, String objectKey) {
        String bucket = normalizeBucket(bucketName);
        String key = normalizeKey(objectKey);

        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();

        try (ResponseInputStream<GetObjectResponse> stream = s3.getObject(request);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(stream, StandardCharsets.UTF_8))) {

            return reader.lines().collect(Collectors.joining("\n"));

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    // ==================== 元信息 ====================

    @Override
    public String getStoreName() {
        return "S3";
    }

    // ==================== 命名规则 ====================

    private String normalizeBucket(String bucketName) {
        if (StringUtils.isBlank(bucketName)) {
            throw new IllegalArgumentException("Bucket name cannot be null or empty");
        }

        String normalized = bucketName.toLowerCase();
        StringBuilder result = new StringBuilder();
        boolean first = true;

        for (char c : normalized.toCharArray()) {
            if (Character.isLetterOrDigit(c) || c == '-' || c == '_') {
                if (first && !Character.isLetter(c)) {
                    result.append('b');
                }
                result.append(c);
                first = false;
            }
        }

        String name = result.toString();
        if (StringUtils.isBlank(name) || !Character.isLetter(name.charAt(0))) {
            name = "b" + name;
        }
        if (name.length() > 63) {
            name = name.substring(0, 63);
        }
        return name;
    }

    private String normalizeKey(String objectKey) {
        if (StringUtils.isBlank(objectKey)) {
            return objectKey;
        }
        objectKey = StringUtils.replace(objectKey, "//", "/");
        if (objectKey.startsWith("/")) {
            objectKey = objectKey.substring(1);
        }
        return objectKey;
    }

    // ==================== 关闭 ====================

    public void close() {
        if (s3 != null) {
            s3.close();
        }
    }

    public static void main(String[] args) {
        S3StoreClient client = new S3StoreClient("http://seaweedfs:8333", "swfs_admin", "Swfs@2026!kx");
//        client.createBucket("flink");
        try {
            String bucket = "flink";
            if (!client.exists(bucket)) {
                client.mkBucket(bucket);
            }
            client.uploadContent(bucket, "test-key", "test-content", true);
            System.out.println("上传成功: s3://" + bucket + "/test-key");
        } catch (RuntimeException e) {
            e.printStackTrace();
        } finally {
            client.close();
        }
    }
}
