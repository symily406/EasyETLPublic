package com.easy.etl.store;

import software.amazon.awssdk.services.s3.S3Client;

import java.io.InputStream;

public interface IStoreClient {

    String getStoreName();

    /**
     * 判断路径/桶是否存在
     */
    boolean exists(String path);


    /**
     * 判断 savepoint 是否完整（_metadata 存在）。
     * 传目录全路径即可，方法内部自动拼 /_metadata。
     */
    boolean savepointExists(String fullPath);


    /**
     * 创建桶
     * @param bucketName
     */
    void mkBucket(String bucketName);


    /**
     * 上传文件
     * @param inputStream 文件流
     * @param key
     * @param overwrite 是否覆盖
     */
    void uploadFile(String bucketName, String key,InputStream inputStream,long fileLength, boolean overwrite);

    /**
     * 上传内容
     * @param bucketName
     * @param objectKey
     * @param content
     * @param overwrite
     */
    String uploadContent(String bucketName, String objectKey,String content, boolean overwrite);
    /**
     * 上传文件
     * @param overwrite 是否覆盖
     */
    void uploadFile(String bucketName, String objectKey, String localFilePath, boolean overwrite);

    InputStream downloadFile(String bucketName, String objectKey);

    void downloadFile(String bucketName, String objectKey, String localFilePath);

    String getFileContent(String bucketName, String objectKey);
}
