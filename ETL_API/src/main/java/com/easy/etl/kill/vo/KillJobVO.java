package com.easy.etl.kill.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.easy.etl.kill.entity.KillJob;
import org.hibernate.validator.constraints.Length;

public class KillJobVO extends KillJob {
    
    private String nomadAddress;
    
    private Integer isAuthEnabled;

    private String namespace;

    private String token;

    private Integer taskType;

    private String jobmanagerRest;
    
    private String executionMethod;

    private String savepointPath;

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

    public Integer getTaskType() {
        return taskType;
    }

    public void setTaskType(Integer taskType) {
        this.taskType = taskType;
    }
}

