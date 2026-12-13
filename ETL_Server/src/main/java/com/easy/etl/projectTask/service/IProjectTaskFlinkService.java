package com.easy.etl.projectTask.service;

import com.easy.etl.projectTask.entity.ProjectTaskFlink;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;

import java.util.List;

/**
 * FLINK任务-服务类
 * @author 邵勇
 * @time 2025-10-08
 */
public interface  IProjectTaskFlinkService extends IBaseService<ProjectTaskFlink> {

	public boolean saveOrUpdateProjectTaskFlink(ProjectTaskFlink projectTaskFlink);

}

