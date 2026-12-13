package com.easy.etl.projectTask.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easy.etl.projectTask.entity.ProjectTaskFlinkSavepointPath;
import com.easy.etl.projectTask.mapper.ProjectTaskFlinkSavepointPathMapper;
import com.easy.etl.projectTask.service.IProjectTaskFlinkSavepointPathService;
import com.spring.boot.ext.plugin.mybatis.service.impl.BaseServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * FLINK任务保存点-服务类
 * @author 邵勇
 * @time 2025-10-08
 */
@Service
public class ProjectTaskFlinkSavepointPathServiceImpl extends BaseServiceImpl<ProjectTaskFlinkSavepointPathMapper, ProjectTaskFlinkSavepointPath> implements IProjectTaskFlinkSavepointPathService {

	@Override
	public boolean saveOrUpdateProjectTaskFlinkSavepointPa(ProjectTaskFlinkSavepointPath projectTaskFlinkSavepointPa) {
		return saveOrUpdate(projectTaskFlinkSavepointPa);
	}

	@Override
	public List<ProjectTaskFlinkSavepointPath> savepointPaths(String taskId) {
		return baseMapper.selectList(
				new LambdaQueryWrapper<ProjectTaskFlinkSavepointPath>().eq(ProjectTaskFlinkSavepointPath::getTaskId, taskId)
						.orderByDesc(ProjectTaskFlinkSavepointPath::getAddTime)
		);
	}

}

