package com.easy.etl.projectTask.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easy.etl.core.entity.BaseEntity;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotEmpty;

/**
 * FLINK任务保存点-实体类
 *
 * @author 邵勇
 * @table TF_PROJECT_TASK_FLINK_SAVEPOINT_PATH
 * @time 2025-10-08
 */
@TableName(value = "TF_PROJECT_TASK_FLINK_SAVEPOINT_PATH", autoResultMap = true)
public class ProjectTaskFlinkSavepointPath extends BaseEntity {

    private static final long serialVersionUID = 1492831266398250588L;

    @TableId(value = "SAVEPOINT_PATH_ID", type = IdType.ASSIGN_ID)
    private String savepointPathId;

    @TableField(value = "TASK_ID")
    private String taskId;
    
    @TableField(value = "SAVEPOINT_PATH")
    private String savepointPath;
    
    @TableField(value = "EXECUTION_NODE")
    private String executionNode;

    public ProjectTaskFlinkSavepointPath() {
        super();
    }

    public String getSavepointPathId() {
        return savepointPathId;
    }

    public void setSavepointPathId(String savepointPathId) {
        this.savepointPathId = savepointPathId;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getSavepointPath() {
        return savepointPath;
    }

    public void setSavepointPath(String savepointPath) {
        this.savepointPath = savepointPath;
    }

    public String getExecutionNode() {
        return executionNode;
    }

    public void setExecutionNode(String executionNode) {
        this.executionNode = executionNode;
    }

}

