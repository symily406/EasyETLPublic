package com.easy.etl.projectTask.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easy.etl.projectTask.dto.ProjectTaskLazyDTO;
import com.easy.etl.projectTask.entity.ProjectTaskLazy;
import com.easy.etl.projectTask.vo.ProjectTaskLazyVo;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;

/**
 * 项目任务依懒-服务类
 * @author 邵勇
 * @time 2024-01-17
 */
public interface  IProjectTaskLazyService extends IBaseService<ProjectTaskLazy> {

    public boolean deleteById(String taskLazyId);

	public boolean saveOrUpdateProjectTaskLazy(List<ProjectTaskLazy> layzs,String taskId);

	IPage<ProjectTaskLazyVo> queryProjectTaskLazyPage(IPage<ProjectTaskLazyVo> page, ProjectTaskLazyDTO param);

	List<ProjectTaskLazyVo> queryProjectTaskLazyAll(ProjectTaskLazyDTO param);

}

