package com.easy.etl.projectTask.mapper;

import java.io.Serializable;
import java.util.List;

import com.baomidou.mybatisplus.annotation.InterceptorIgnore;
import com.easy.etl.projectTask.dto.ProjectTaskLazyDTO;
import com.easy.etl.projectTask.entity.ProjectTaskLazy;
import com.easy.etl.projectTask.vo.ProjectTaskLazyVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;

/**
 * 项目任务依懒-接口
 * @author 邵勇
 * @time 2024-01-17
 */
@Mapper
public interface ProjectTaskLazyMapper extends MapperDao<ProjectTaskLazy> {

	default boolean deleteById(String taskLazyId) {
		deleteAbsoluteById(taskLazyId);
		return true;
	}

	List<ProjectTaskLazyVo> queryProjectTaskLazyPage(IPage<ProjectTaskLazyVo> page, @Param("param") ProjectTaskLazyDTO param);

	List<ProjectTaskLazyVo> queryProjectTaskLazyAll(@Param("param")ProjectTaskLazyDTO  param);

}

