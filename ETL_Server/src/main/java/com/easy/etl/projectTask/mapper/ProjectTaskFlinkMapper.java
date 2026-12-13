package com.easy.etl.projectTask.mapper;

import com.easy.etl.projectTask.entity.ProjectTaskFlink;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import org.apache.ibatis.annotations.Mapper;

/**
 * FLINK任务-接口
 * @author 邵勇
 * @time 2025-10-08
 */
@Mapper
public interface ProjectTaskFlinkMapper extends MapperDao<ProjectTaskFlink> {

}

