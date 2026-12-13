package com.easy.etl.backup.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.easy.etl.projectTask.entity.ProjectTaskFlink;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotEmpty;

/**
 * FLINK任务备份-实体类
 *
 * @author 邵勇
 * @table TF_PROJECT_TASK_FLINK__BACKUP
 * @time 2025-10-08
 */
@TableName(value = "TF_PROJECT_TASK_FLINK__BACKUP", autoResultMap = true)
public class ProjectTaskFlinkBackup extends ProjectTaskFlink {

    private static final long serialVersionUID = 1492831266398250588L;

    @TableField(value = "BACKUP_TASK_ID")
    private String backupTaskId;

    public String getBackupTaskId() {
        return backupTaskId;
    }

    public void setBackupTaskId(String backupTaskId) {
        this.backupTaskId = backupTaskId;
    }
}

