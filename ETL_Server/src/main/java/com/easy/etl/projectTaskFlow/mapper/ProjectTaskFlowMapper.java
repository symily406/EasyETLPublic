package com.easy.etl.projectTaskFlow.mapper;

import java.util.List;

import com.easy.etl.projectTaskFlow.dto.ProjectTaskFlowDTO;
import com.easy.etl.projectTaskFlow.entity.ProjectTaskFlow;
import com.easy.etl.projectTaskFlow.vo.ProjectTaskFlowVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;

/**
 * 项目工作流-接口
 * @author 邵勇
 * @time 2024-01-17
 */
@Mapper
public interface ProjectTaskFlowMapper extends MapperDao<ProjectTaskFlow> {

	List<ProjectTaskFlowVo> queryProjectTaskFlowPage(IPage<ProjectTaskFlowVo> page, @Param("param") ProjectTaskFlowDTO param);

	List<ProjectTaskFlowVo> queryProjectTaskFlowAll(@Param("param")ProjectTaskFlowDTO  param);

	ProjectTaskFlowVo queryProjectTaskFlowByCondition(@Param("param")ProjectTaskFlowDTO  param);
	
}

