package com.easy.etl.projectTask.service;

import java.util.List;

import com.easy.etl.projectTask.entity.ProjectTaskFlinkSavepointPath;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;

/**
 * FLINK任务保存点-服务类
 * @author 邵勇
 * @time 2025-10-08
 */
public interface  IProjectTaskFlinkSavepointPathService extends IBaseService<ProjectTaskFlinkSavepointPath> {

	public boolean saveOrUpdateProjectTaskFlinkSavepointPa(ProjectTaskFlinkSavepointPath projectTaskFlinkSavepointPa);

	public List<ProjectTaskFlinkSavepointPath> savepointPaths(String taskId);
}

