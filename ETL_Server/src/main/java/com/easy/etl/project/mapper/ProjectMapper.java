package com.easy.etl.project.mapper;

import java.util.List;

import com.easy.etl.project.dto.ProjectDTO;
import com.easy.etl.project.entity.Project;
import com.easy.etl.project.vo.ProjectVo;
import com.spring.boot.permissions.annotation.DataPermission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import org.apache.ibatis.session.ResultHandler;

/**
 * 项目管理-接口
 * @author 邵勇
 * @time 2024-01-17
 */
@Mapper
public interface ProjectMapper extends MapperDao<Project> {

	@DataPermission(tableName = "TF_PROJECT",tableAlias = "D")
	List<ProjectVo> queryProjectPage(IPage<ProjectVo> page, @Param("param") ProjectDTO param);

	@DataPermission(tableName = "TF_PROJECT",tableAlias = "D")
	List<ProjectVo> queryProjectAll(@Param("param")ProjectDTO  param);

	@DataPermission(tableName = "TF_PROJECT",tableAlias = "D")
	ProjectVo queryProjectByCondition(@Param("param")ProjectDTO  param);
	
}

