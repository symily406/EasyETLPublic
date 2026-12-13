package com.easy.etl.projectTask.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import com.easy.etl.core.entity.BaseEntity;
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

/**
 * 项目任务依懒-实体类
 *
 * @author 邵勇
 * @table TF_PROJECT_TASK_LAZY
 * @time 2024-01-17
 */
@TableName(value = "TF_PROJECT_TASK_LAZY", autoResultMap = true)
public class ProjectTaskLazy extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1492831266398250588L;

    @TableId(value = "TASK_LAZY_ID", type = IdType.ASSIGN_ID)
    private String taskLazyId;

    @TableField(value = "TASK_ID")
    private String taskId;
    
    @TableField(value = "LAZY_TASK_ID")
    private String lazyTaskId;

    public ProjectTaskLazy() {
        super();
    }

    public String getTaskLazyId() {
        return taskLazyId;
    }

    public void setTaskLazyId(String taskLazyId) {
        this.taskLazyId = taskLazyId;
    }

	@DateTimeFormat(pattern="yyyy-MM-dd HH:mm:ss")
	@JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
	@JsonDeserialize(using = LocalDateTimeDeserializer.class)
	@JsonSerialize(using = LocalDateTimeSerializer.class)
	@TableField(value = "ADD_TIME", fill = FieldFill.INSERT)
	private LocalDateTime addTime;

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getLazyTaskId() {
        return lazyTaskId;
    }

    public void setLazyTaskId(String lazyTaskId) {
        this.lazyTaskId = lazyTaskId;
    }

	public LocalDateTime getAddTime() {
		return addTime;
	}

	public void setAddTime(LocalDateTime addTime) {
		this.addTime = addTime;
	}
}

