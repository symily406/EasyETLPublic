package com.easy.etl.runTaskJob.model;

import java.io.Serializable;

public class DataTransferStats implements Serializable {
    
    private long writeSucceedRecords;

    private long readSucceedRecords;

    private long totalErrorBytes;

    private long writeSucceedBytes;

    private long byteSpeed;

    private long totalErrorRecords;

    private long recordSpeed;

    private long waitReaderTime;

    private long writeReceivedBytes;

    private long waitWriterTime;

    private double percentage;

    private long totalReadRecords;

    private long writeReceivedRecords;

    private long readSucceedBytes;

    private long totalReadBytes;

    public long getWriteSucceedRecords() {
        return writeSucceedRecords;
    }

    public void setWriteSucceedRecords(long writeSucceedRecords) {
        this.writeSucceedRecords = writeSucceedRecords;
    }

    public long getReadSucceedRecords() {
        return readSucceedRecords;
    }

    public void setReadSucceedRecords(long readSucceedRecords) {
        this.readSucceedRecords = readSucceedRecords;
    }

    public long getTotalErrorBytes() {
        return totalErrorBytes;
    }

    public void setTotalErrorBytes(long totalErrorBytes) {
        this.totalErrorBytes = totalErrorBytes;
    }

    public long getWriteSucceedBytes() {
        return writeSucceedBytes;
    }

    public void setWriteSucceedBytes(long writeSucceedBytes) {
        this.writeSucceedBytes = writeSucceedBytes;
    }

    public long getByteSpeed() {
        return byteSpeed;
    }

    public void setByteSpeed(long byteSpeed) {
        this.byteSpeed = byteSpeed;
    }

    public long getTotalErrorRecords() {
        return totalErrorRecords;
    }

    public void setTotalErrorRecords(long totalErrorRecords) {
        this.totalErrorRecords = totalErrorRecords;
    }

    public long getRecordSpeed() {
        return recordSpeed;
    }

    public void setRecordSpeed(long recordSpeed) {
        this.recordSpeed = recordSpeed;
    }

    public long getWaitReaderTime() {
        return waitReaderTime;
    }

    public void setWaitReaderTime(long waitReaderTime) {
        this.waitReaderTime = waitReaderTime;
    }

    public long getWriteReceivedBytes() {
        return writeReceivedBytes;
    }

    public void setWriteReceivedBytes(long writeReceivedBytes) {
        this.writeReceivedBytes = writeReceivedBytes;
    }

    public long getWaitWriterTime() {
        return waitWriterTime;
    }

    public void setWaitWriterTime(long waitWriterTime) {
        this.waitWriterTime = waitWriterTime;
    }

    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }

    public long getTotalReadRecords() {
        return totalReadRecords;
    }

    public void setTotalReadRecords(long totalReadRecords) {
        this.totalReadRecords = totalReadRecords;
    }

    public long getWriteReceivedRecords() {
        return writeReceivedRecords;
    }

    public void setWriteReceivedRecords(long writeReceivedRecords) {
        this.writeReceivedRecords = writeReceivedRecords;
    }

    public long getReadSucceedBytes() {
        return readSucceedBytes;
    }

    public void setReadSucceedBytes(long readSucceedBytes) {
        this.readSucceedBytes = readSucceedBytes;
    }

    public long getTotalReadBytes() {
        return totalReadBytes;
    }

    public void setTotalReadBytes(long totalReadBytes) {
        this.totalReadBytes = totalReadBytes;
    }
}

