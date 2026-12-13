package com.easy.etl.store.hadoop;

import com.easy.etl.store.IStoreClient;
import org.apache.commons.lang3.StringUtils;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.FSDataInputStream;
import org.apache.hadoop.fs.FSDataOutputStream;
import org.apache.hadoop.fs.FileSystem;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.IOUtils;
import org.apache.hadoop.security.UserGroupInformation;
import software.amazon.awssdk.services.s3.S3Client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

public class HadoopClient implements IStoreClient {
    private final String storeName = "Hadoop";
    private FileSystem fs;

    public HadoopClient(String endpoint) {
        init(endpoint, null, null, null);
    }

    public HadoopClient(String endpoint, String hadoopUserName) {
        init(endpoint, hadoopUserName, null, null);
    }

    public HadoopClient(String endpoint, String hadoopUserName, String principal, String keytab) {
        init(endpoint, hadoopUserName, principal, keytab);
    }

    public void init(String endpoint, String hadoopUserName, String principal, String keytab) {
        Configuration conf = new Configuration();
        try {
            conf.set("fs.defaultFS", endpoint);
            conf.set("fs.file.impl", "org.apache.hadoop.fs.LocalFileSystem");
            conf.set("fs.hdfs.impl", "org.apache.hadoop.hdfs.DistributedFileSystem");
            if (StringUtils.isNotBlank(hadoopUserName)) {
                System.setProperty("HADOOP_USER_NAME", hadoopUserName);
            }
            UserGroupInformation.setConfiguration(conf);
            if (StringUtils.isNotBlank(principal) && StringUtils.isNotBlank(keytab)) {
                conf.set("hadoop.security.authentication", "kerberos");
                UserGroupInformation.loginUserFromKeytab(principal, keytab);
            }
            fs = FileSystem.get(conf);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    public String getStoreName() {
        return storeName;
    }

    @Override
    public boolean exists(String path) {
        try {
            Path dirPath = new Path(path);
            if (fs.exists(dirPath)) {
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    @Override
    public boolean savepointExists(String fullPath) {
        String p = fullPath.trim();
        String metaPath = p.endsWith("/") ? p + "_metadata" : p + "/_metadata";
        return hdfsExists(metaPath);
    }

    private boolean hdfsExists(String fullPathWithMeta) {
        try {
            return fs.exists(new Path(fullPathWithMeta));
        } catch (Exception e) {
            throw new RuntimeException("HDFS 检查失败: " + fullPathWithMeta, e);
        }
    }


    @Override
    public void mkBucket(String bucketName) {
        try {
            bucketName = normalizeBucketName(bucketName);
            Path dirPath = new Path(bucketName);
            if (!exists(bucketName)) {
                boolean created = fs.mkdirs(dirPath);
                System.out.println("文件夹创建结果: " + created);
            } else {
                System.out.println("文件夹已存在: " + dirPath);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void uploadFile(String bucketName, String objectKey, InputStream inputStream, long fileLength, boolean overwrite) {
        String path = filePath(normalizeBucketName(bucketName), objectKey);
        Path hdfsFilePath = new Path(path);
        try (FSDataOutputStream outputStream = fs.create(hdfsFilePath, overwrite)) {
            IOUtils.copyBytes(inputStream, outputStream, 4096, true);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public String uploadContent(String bucketName, String objectKey, String content, boolean overwrite) {
        String path = filePath(normalizeBucketName(bucketName), objectKey);
        Path hdfsFilePath = new Path(path);
        try (FSDataOutputStream outputStream = fs.create(hdfsFilePath, overwrite)) {
            outputStream.write(content.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e) {
            e.printStackTrace();
        }
        return path;
    }

    @Override
    public void uploadFile(String bucketName, String objectKey, String localFilePath, boolean overwrite) {
        String path = filePath(normalizeBucketName(bucketName), objectKey);
        Path hdfsFilePath = new Path(path);
        try {
            fs.copyFromLocalFile(new Path(localFilePath), hdfsFilePath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public InputStream downloadFile(String bucketName, String objectKey) {
        InputStream inputStream = null;
        String path = filePath(normalizeBucketName(bucketName), objectKey);
        try {
            Path hdfsFilePath = new Path(path);
            if (fs.exists(hdfsFilePath)) {
                inputStream = fs.open(hdfsFilePath);
            }
            fs.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        return inputStream;
    }

    @Override
    public void downloadFile(String bucketName, String objectKey, String localFilePath) {
        String path = filePath(normalizeBucketName(bucketName), objectKey);
        Path downloadLocalPath = new Path(path);
        try {
            fs.copyToLocalFile(new Path(localFilePath), downloadLocalPath);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public String getFileContent(String bucketName, String objectKey) {
        String content = "";
        String path = filePath(normalizeBucketName(bucketName), objectKey);
        try (FSDataInputStream inputStream = fs.open(new Path(path));
             BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            content = reader.lines().collect(Collectors.joining("\n"));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return content;
    }

    /**
     * 处理key路径
     *
     * @return
     */
    private String filePath(String bucketName, String objectKey) {
        String filePath = bucketName.concat("/").concat(objectKey);
        filePath = StringUtils.replace(filePath, "//", "/");
        return filePath;
    }

    /**
     * 规范化 bucket 名称
     * RustFS 要求: 只能包含 ASCII 字母、数字、下划线和连字符,且必须以字母开头
     *
     * @param bucketName 原始 bucket 名称
     * @return 规范化后的 bucket 名称
     */
    private String normalizeBucketName(String bucketName) {
        if (bucketName == null || bucketName.isEmpty()) {
            throw new IllegalArgumentException("Bucket name cannot be null or empty");
        }

        String normalized = bucketName.toLowerCase();

        StringBuilder result = new StringBuilder();
        boolean firstCharAdded = false;

        for (char c : normalized.toCharArray()) {
            if (Character.isLetter(c) || Character.isDigit(c) || c == '_' || c == '-') {
                result.append(c);
                firstCharAdded = true;
            } else if (!firstCharAdded && !Character.isLetter(c)) {
                if (Character.isDigit(c)) {
                    result.append('b').append(c);
                    firstCharAdded = true;
                }
            }
        }

        String finalName = result.toString();
        if (finalName.isEmpty()) {
            finalName = "bucket-" + System.currentTimeMillis();
        } else if (!Character.isLetter(finalName.charAt(0))) {
            finalName = "b" + finalName;
        }

        if (finalName.length() > 63) {
            finalName = finalName.substring(0, 63);
        }
        finalName = "/" + finalName;
        return StringUtils.replace(finalName, "//", "/");
    }
}
