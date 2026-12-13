package com.easy.etl.projectTask.service.impl;
import java.util.List;

import com.easy.etl.projectTask.entity.ProjectTaskFlink;
import com.easy.etl.projectTask.mapper.ProjectTaskFlinkMapper;
import com.easy.etl.projectTask.service.IProjectTaskFlinkService;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.service.impl.BaseServiceImpl;

/**
 * FLINK任务-服务类
 * @author 邵勇
 * @time 2025-10-08
 */
@Service
public class ProjectTaskFlinkServiceImpl extends BaseServiceImpl<ProjectTaskFlinkMapper, ProjectTaskFlink> implements IProjectTaskFlinkService {

	@Override
	public boolean saveOrUpdateProjectTaskFlink(ProjectTaskFlink projectTaskFlink) {
		return saveOrUpdate(projectTaskFlink);
	}
}

