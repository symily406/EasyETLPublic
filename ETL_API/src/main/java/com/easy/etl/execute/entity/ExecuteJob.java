package com.easy.etl.execute.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.easy.etl.common.conf.Store;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;
import org.hibernate.validator.constraints.Length;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Date;

/**
 * 执行器任务表-实体类
 *
 * @author 邵勇
 * @table TF_EXECUTE_JOB
 * @time 2025-10-08
 */
@TableName(value = "TF_EXECUTE_JOB", autoResultMap = true)
public class ExecuteJob extends Store implements Serializable {

    private static final long serialVersionUID = 1492831266398250588L;

    @TableField(value = "ID", exist = false)
    private String id;

    @TableField(value = "COMPANY_ID", exist = false)
    private String companyId;
    
    @TableField(value = "ORG_ID", exist = false)
    private String orgId;
    @TableField(value = "ALLOW_EDIT", exist = false)
    private Integer allowEdit;
    @TableField(value = "ALLOW_DELETE",exist=false)
    private Integer allowDelete;
    @TableField(value = "ENABLE",exist=false)
    private Integer enable;
    @TableField(value = "IS_DEL",exist=false)
    private Integer isDel;
    @TableField(value = "ADD_USER_ID",exist=false)
    private String addUserId;
    @TableField(value = "UPDATE_TIME",exist=false)
    private LocalDateTime updateTime;
    @TableField(value = "UPDATE_USER_ID",exist=false)
    private String updateUserId;
    @TableField(value ="VERSION",exist=false)
    private Integer version;
    @TableField(value ="SHOW_ORDER",exist=false)
    private Integer showOrder;

    @TableField(value = "HADOOP_USER_NAME",exist=false)
    private String hadoopUserName;
    @TableField(value = "IS_KERBEROS",exist=false)
    private Integer isKerberos;

    @TableField(value = "PRINCIPAL",exist=false)
    private String principal;

    @TableField(value = "KEYTAB",exist=false)
    private String keytab;

    @TableId(value = "JOB_ID", type = IdType.ASSIGN_ID)
    private String jobId;

    @TableField(value = "TASK_ID")
    private String taskId;

    @TableField(value = "APPLICATION_ID")
    private String applicationId;

    @TableField(value = "DB_TYPE")
    private String dbType;
    
    @TableField(value = "TASK_TYPE")
    private Integer taskType;
    
    @TableField(value = "ADD_TYPE")
    private Integer addType;
    
    @TableField(value = "HAS_RESULT")
    private Integer hasResult;
    
    @TableField(value = "RUN_NUM")
    private Integer runNum;
    
    @TableField(value = "IP")
    private String ip;
    
    @TableField(value = "COMPLETION_TIME")
    private Date completionTime;
    
    @TableField(value = "STATUS")
    private Integer status;
    
    @TableField(value = "IS_MONITOR")
    private Integer isMonitor;

    @TableField(value = "STORE_KEY")
    private String storeKey;
    
    @TableField(value = "BUCKET_NAME")
    private String bucketName;

    @TableField(value = "NOMAD_ADDRESS")
    private String nomadAddress;
    
    @TableField(value = "IS_AUTH_ENABLED")
    private Integer isAuthEnabled;

    @TableField(value = "NAMESPACE")
    private String namespace;

    @TableField(value = "TOKEN")
    private String token;

    @TableField(value = "JDBC_URL")
    private String jdbcUrl;
    
    @TableField(value = "JDBC_DRIVE")
    private String jdbcDrive;
    
    @TableField(value = "USER_NAME")
    private String userName;
    
    @TableField(value = "PASSWORD")
    private String password;

    @TableField(value = "JOBMANAGER_REST")
    private String jobmanagerRest;
    @TableField(value = "EXECUTION_METHOD")
    private String executionMethod;

    @TableField(value = "SAVEPOINT_PATH")
    private String savepointPath;

    @TableField(value = "MESSAGE_PUSH")
    private Integer messagePush;

    public ExecuteJob() {
        super();
    }

    public String getJobId() {
        return jobId;
    }

    public void setJobId(String jobId) {
        this.jobId = jobId;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getDbType() {
        return dbType;
    }

    public void setDbType(String dbType) {
        this.dbType = dbType;
    }

    public Integer getTaskType() {
        return taskType;
    }

    public void setTaskType(Integer taskType) {
        this.taskType = taskType;
    }

    public Integer getAddType() {
        return addType;
    }

    public void setAddType(Integer addType) {
        this.addType = addType;
    }

    public Integer getHasResult() {
        return hasResult;
    }

    public void setHasResult(Integer hasResult) {
        this.hasResult = hasResult;
    }

    public Integer getRunNum() {
        return runNum;
    }

    public void setRunNum(Integer runNum) {
        this.runNum = runNum;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public Date getCompletionTime() {
        return completionTime;
    }

    public void setCompletionTime(Date completionTime) {
        this.completionTime = completionTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getIsMonitor() {
        return isMonitor;
    }

    public void setIsMonitor(Integer isMonitor) {
        this.isMonitor = isMonitor;
    }

    public String getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(String applicationId) {
        this.applicationId = applicationId;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public void setId(String id) {
        this.id = id;
    }

    public String getStoreKey() {
        return storeKey;
    }

    public void setStoreKey(String storeKey) {
        this.storeKey = storeKey;
    }

    public String getBucketName() {
        return bucketName;
    }

    public void setBucketName(String bucketName) {
        this.bucketName = bucketName;
    }

    @Override
    public String getCompanyId() {
        return companyId;
    }

    @Override
    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }

    @Override
    public String getOrgId() {
        return orgId;
    }

    @Override
    public void setOrgId(String orgId) {
        this.orgId = orgId;
    }

    @Override
    public Integer getAllowEdit() {
        return allowEdit;
    }

    @Override
    public void setAllowEdit(Integer allowEdit) {
        this.allowEdit = allowEdit;
    }

    @Override
    public Integer getAllowDelete() {
        return allowDelete;
    }

    @Override
    public void setAllowDelete(Integer allowDelete) {
        this.allowDelete = allowDelete;
    }

    @Override
    public Integer getEnable() {
        return enable;
    }

    @Override
    public void setEnable(Integer enable) {
        this.enable = enable;
    }

    @Override
    public Integer getIsDel() {
        return isDel;
    }

    @Override
    public void setIsDel(Integer isDel) {
        this.isDel = isDel;
    }

    @Override
    public String getAddUserId() {
        return addUserId;
    }

    @Override
    public void setAddUserId(String addUserId) {
        this.addUserId = addUserId;
    }

    @Override
    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    @Override
    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    @Override
    public String getUpdateUserId() {
        return updateUserId;
    }

    @Override
    public void setUpdateUserId(String updateUserId) {
        this.updateUserId = updateUserId;
    }

    @Override
    public Integer getVersion() {
        return version;
    }

    @Override
    public void setVersion(Integer version) {
        this.version = version;
    }

    @Override
    public Integer getShowOrder() {
        return showOrder;
    }

    @Override
    public void setShowOrder(Integer showOrder) {
        this.showOrder = showOrder;
    }

    @Override
    public String getHadoopUserName() {
        return hadoopUserName;
    }

    @Override
    public void setHadoopUserName(String hadoopUserName) {
        this.hadoopUserName = hadoopUserName;
    }

    @Override
    public Integer getIsKerberos() {
        return isKerberos;
    }

    @Override
    public void setIsKerberos(Integer isKerberos) {
        this.isKerberos = isKerberos;
    }

    @Override
    public String getPrincipal() {
        return principal;
    }

    @Override
    public void setPrincipal(String principal) {
        this.principal = principal;
    }

    @Override
    public String getKeytab() {
        return keytab;
    }

    @Override
    public void setKeytab(String keytab) {
        this.keytab = keytab;
    }

    public String getNomadAddress() {
        return nomadAddress;
    }

    public void setNomadAddress(String nomadAddress) {
        this.nomadAddress = nomadAddress;
    }

    public Integer getIsAuthEnabled() {
        return isAuthEnabled;
    }

    public void setIsAuthEnabled(Integer isAuthEnabled) {
        this.isAuthEnabled = isAuthEnabled;
    }

    public String getNamespace() {
        return namespace;
    }

    public void setNamespace(String namespace) {
        this.namespace = namespace;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public Integer getMessagePush() {
        return messagePush;
    }

    public void setMessagePush(Integer messagePush) {
        this.messagePush = messagePush;
    }

    public String getJdbcUrl() {
        return jdbcUrl;
    }

    public void setJdbcUrl(String jdbcUrl) {
        this.jdbcUrl = jdbcUrl;
    }

    public String getJdbcDrive() {
        return jdbcDrive;
    }

    public void setJdbcDrive(String jdbcDrive) {
        this.jdbcDrive = jdbcDrive;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getJobmanagerRest() {
        return jobmanagerRest;
    }

    public void setJobmanagerRest(String jobmanagerRest) {
        this.jobmanagerRest = jobmanagerRest;
    }

    public String getExecutionMethod() {
        return executionMethod;
    }

    public void setExecutionMethod(String executionMethod) {
        this.executionMethod = executionMethod;
    }

    public String getSavepointPath() {
        return savepointPath;
    }

    public void setSavepointPath(String savepointPath) {
        this.savepointPath = savepointPath;
    }
}

