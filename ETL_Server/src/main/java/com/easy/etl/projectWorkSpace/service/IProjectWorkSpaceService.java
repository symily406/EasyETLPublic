package com.easy.etl.projectWorkSpace.service;

import java.util.List;

import com.easy.etl.projectWorkSpace.dto.ProjectWorkSpaceDTO;
import com.easy.etl.projectWorkSpace.entity.ProjectWorkSpace;
import com.easy.etl.projectWorkSpace.vo.ProjectWorkSpaceVo;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;

/**
 * 项目工作空间-服务类
 * @author 邵勇
 * @time 2024-01-17
 */
public interface  IProjectWorkSpaceService extends IBaseService<ProjectWorkSpace> {

	public boolean saveOrUpdateProjectWorkSpace(ProjectWorkSpace projectWorkSpace);

	List<ProjectWorkSpaceVo> queryProjectWorkSpaceAll(ProjectWorkSpaceDTO param);
}

