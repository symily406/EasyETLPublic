package com.easy.etl.backup.mapper;

import com.easy.etl.backup.entity.ProjectTaskFlinkBackup;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;
import org.apache.ibatis.annotations.Mapper;

/**
 * FLINK任务备份-接口
 * @author 邵勇
 * @time 2025-10-08
 */
@Mapper
public interface ProjectTaskFlinkBackupMapper extends MapperDao<ProjectTaskFlinkBackup> {

}

