package com.easy.etl.projectTask.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easy.etl.core.entity.BaseEntity;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotEmpty;

/**
 * FLINK任务-实体类
 *
 * @author 邵勇
 * @table TF_PROJECT_TASK_FLINK
 * @time 2025-10-08
 */
@TableName(value = "TF_PROJECT_TASK_FLINK", autoResultMap = true)
public class ProjectTaskFlink extends BaseEntity {

    private static final long serialVersionUID = 1492831266398250588L;

    @TableId(value = "TASK_ID", type = IdType.ASSIGN_ID)
    private String taskId;

    @TableField(value = "PROJECT_ID")
    private String projectId;
    
    @TableField(value = "PARALLELISM_TYPE")
    private Integer parallelismType;
    
    @TableField(value = "PARALLELISM")
    private Integer parallelism;
    
    @TableField(value = "SAVEPOINT_STRATEGY")
    private String savepointStrategy;
    
    @TableField(value = "SAVEPOINT_PATH")
    private String savepointPath;
    
    @TableField(value = "EXECUTION_METHOD")
    private String executionMethod;
    
    @TableField(value = "WEB_UI")
    private String webUi;
    
    @TableField(value = "RUN_STATUS")
    private Integer runStatus;

    public ProjectTaskFlink() {
        super();
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getProjectId() {
        return projectId;
    }

    public void setProjectId(String projectId) {
        this.projectId = projectId;
    }

    public Integer getParallelismType() {
        return parallelismType;
    }

    public void setParallelismType(Integer parallelismType) {
        this.parallelismType = parallelismType;
    }

    public Integer getParallelism() {
        return parallelism;
    }

    public void setParallelism(Integer parallelism) {
        this.parallelism = parallelism;
    }

    public String getSavepointStrategy() {
        return savepointStrategy;
    }

    public void setSavepointStrategy(String savepointStrategy) {
        this.savepointStrategy = savepointStrategy;
    }

    public String getSavepointPath() {
        return savepointPath;
    }

    public void setSavepointPath(String savepointPath) {
        this.savepointPath = savepointPath;
    }

    public String getExecutionMethod() {
        return executionMethod;
    }

    public void setExecutionMethod(String executionMethod) {
        this.executionMethod = executionMethod;
    }

    public String getWebUi() {
        return webUi;
    }

    public void setWebUi(String webUi) {
        this.webUi = webUi;
    }

    public Integer getRunStatus() {
        return runStatus;
    }

    public void setRunStatus(Integer runStatus) {
        this.runStatus = runStatus;
    }

}

