package com.easy.etl.project.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easy.etl.project.dto.ProjectDTO;
import com.easy.etl.project.entity.Project;
import com.easy.etl.project.vo.ProjectVo;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;

/**
 * 项目管理-服务类
 * @author 邵勇
 * @time 2024-01-17
 */
public interface  IProjectService extends IBaseService<Project> {

	public boolean saveOrUpdateProject(Project project,String workSpaces);

	IPage<ProjectVo> queryProjectPage(IPage<ProjectVo> page, ProjectDTO param);

	List<ProjectVo> queryProjectAll(ProjectDTO param);

	public ProjectVo queryProjectByCondition(ProjectDTO param);
	
}

