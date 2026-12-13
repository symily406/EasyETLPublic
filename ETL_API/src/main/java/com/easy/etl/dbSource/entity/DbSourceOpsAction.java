package com.easy.etl.dbSource.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easy.etl.core.entity.BaseEntity;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import jakarta.validation.constraints.NotEmpty;
import org.hibernate.validator.constraints.Length;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * 数据源运维动作配置表-实体类
 *
 * @author 邵勇
 * @table TD_DB_SOURCE_OPS_ACTION
 * @time 2025-10-08
 */
@TableName(value = "TD_DB_SOURCE_OPS_ACTION", autoResultMap = true)
public class DbSourceOpsAction extends BaseEntity {

    private static final long serialVersionUID = 1492831266398250588L;

    @TableId(value = "OPS_ACTION_ID", type = IdType.ASSIGN_ID)
    private String opsActionId;

    @TableField(value = "DB_SOURCE_ID")
    private String dbSourceId;
    
    @TableField(value = "METADATA_ENABLED")
    private Integer metadataEnabled;
    
    @TableField(value = "METADATA_CRON")
    private String metadataCron;
    
    @TableField(value = "METADATA_NEXT_EXECUTE_TIME")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    private LocalDateTime metadataNextExecuteTime;

    @TableField(value = "MAINTENANCE_ENABLED")
    private Integer maintenanceEnabled;

    @TableField(value = "REWRITE_DATA_FILES_ENABLED")
    private Integer rewriteDataFilesEnabled;
    
    @TableField(value = "EXPIRE_SNAPSHOTS_ENABLED")
    private Integer expireSnapshotsEnabled;
    
    @TableField(value = "EXPIRE_SNAPSHOTS_RETAIN_LAST")
    private Integer expireSnapshotsRetainLast;
    
    @TableField(value = "EXPIRE_SNAPSHOTS_METHOD")
    private Integer expireSnapshotsMethod;

    @TableField(value = "EXPIRE_SNAPSHOTS_CLEAR_TIME")
    private Integer expireSnapshotsClearTime;

    @TableField(value = "REMOVE_ORPHAN_FILES_ENABLED")
    private Integer removeOrphanFilesEnabled;
    
    @TableField(value = "REMOVE_ORPHAN_FILES_OLDER_HOURS")
    private Integer removeOrphanFilesOlderHours;
    
    @TableField(value = "REWRITE_MANIFESTS_ENABLED")
    private Integer rewriteManifestsEnabled;
    
    @TableField(value = "MAINTENANCE_CRON")
    private String maintenanceCron;
    
    @TableField(value = "MAINTENANCE_NEXT_EXECUTE_TIME")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    private LocalDateTime maintenanceNextExecuteTime;

    public DbSourceOpsAction() {
        super();
    }

    public String getOpsActionId() {
        return opsActionId;
    }

    public void setOpsActionId(String opsActionId) {
        this.opsActionId = opsActionId;
    }

    public String getDbSourceId() {
        return dbSourceId;
    }

    public void setDbSourceId(String dbSourceId) {
        this.dbSourceId = dbSourceId;
    }

    public Integer getMetadataEnabled() {
        return metadataEnabled;
    }

    public void setMetadataEnabled(Integer metadataEnabled) {
        this.metadataEnabled = metadataEnabled;
    }

    public String getMetadataCron() {
        return metadataCron;
    }

    public void setMetadataCron(String metadataCron) {
        this.metadataCron = metadataCron;
    }

    public LocalDateTime getMetadataNextExecuteTime() {
        return metadataNextExecuteTime;
    }

    public void setMetadataNextExecuteTime(LocalDateTime metadataNextExecuteTime) {
        this.metadataNextExecuteTime = metadataNextExecuteTime;
    }

    public Integer getRewriteDataFilesEnabled() {
        return rewriteDataFilesEnabled;
    }

    public void setRewriteDataFilesEnabled(Integer rewriteDataFilesEnabled) {
        this.rewriteDataFilesEnabled = rewriteDataFilesEnabled;
    }

    public Integer getExpireSnapshotsEnabled() {
        return expireSnapshotsEnabled;
    }

    public void setExpireSnapshotsEnabled(Integer expireSnapshotsEnabled) {
        this.expireSnapshotsEnabled = expireSnapshotsEnabled;
    }

    public Integer getExpireSnapshotsRetainLast() {
        return expireSnapshotsRetainLast;
    }

    public void setExpireSnapshotsRetainLast(Integer expireSnapshotsRetainLast) {
        this.expireSnapshotsRetainLast = expireSnapshotsRetainLast;
    }

    public Integer getExpireSnapshotsMethod() {
        return expireSnapshotsMethod;
    }

    public void setExpireSnapshotsMethod(Integer expireSnapshotsMethod) {
        this.expireSnapshotsMethod = expireSnapshotsMethod;
    }

    public Integer getRemoveOrphanFilesEnabled() {
        return removeOrphanFilesEnabled;
    }

    public void setRemoveOrphanFilesEnabled(Integer removeOrphanFilesEnabled) {
        this.removeOrphanFilesEnabled = removeOrphanFilesEnabled;
    }

    public Integer getRemoveOrphanFilesOlderHours() {
        return removeOrphanFilesOlderHours;
    }

    public void setRemoveOrphanFilesOlderHours(Integer removeOrphanFilesOlderHours) {
        this.removeOrphanFilesOlderHours = removeOrphanFilesOlderHours;
    }

    public Integer getRewriteManifestsEnabled() {
        return rewriteManifestsEnabled;
    }

    public void setRewriteManifestsEnabled(Integer rewriteManifestsEnabled) {
        this.rewriteManifestsEnabled = rewriteManifestsEnabled;
    }

    public String getMaintenanceCron() {
        return maintenanceCron;
    }

    public void setMaintenanceCron(String maintenanceCron) {
        this.maintenanceCron = maintenanceCron;
    }

    public LocalDateTime getMaintenanceNextExecuteTime() {
        return maintenanceNextExecuteTime;
    }

    public void setMaintenanceNextExecuteTime(LocalDateTime maintenanceNextExecuteTime) {
        this.maintenanceNextExecuteTime = maintenanceNextExecuteTime;
    }

    public Integer getMaintenanceEnabled() {
        return maintenanceEnabled;
    }

    public void setMaintenanceEnabled(Integer maintenanceEnabled) {
        this.maintenanceEnabled = maintenanceEnabled;
    }

    public Integer getExpireSnapshotsClearTime() {
        return expireSnapshotsClearTime;
    }

    public void setExpireSnapshotsClearTime(Integer expireSnapshotsClearTime) {
        this.expireSnapshotsClearTime = expireSnapshotsClearTime;
    }
}

