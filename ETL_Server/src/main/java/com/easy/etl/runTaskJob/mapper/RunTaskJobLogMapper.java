package com.easy.etl.runTaskJob.mapper;

import java.util.List;

import com.easy.etl.runTaskJob.dto.RunTaskJobLogDTO;
import com.easy.etl.runTaskJob.entity.RunTaskJobLog;
import com.easy.etl.runTaskJob.vo.RunTaskJobLogVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;

/**
 * 任务运行日志-接口
 * @author 邵勇
 * @time 2024-01-17
 */
@Mapper
public interface RunTaskJobLogMapper extends MapperDao<RunTaskJobLog> {

	List<RunTaskJobLogVo> queryRunTaskJobLogPage(IPage<RunTaskJobLogVo> page, @Param("param") RunTaskJobLogDTO param);

	List<RunTaskJobLogVo> queryRunTaskJobLogAll(@Param("param")RunTaskJobLogDTO  param);

	RunTaskJobLogVo queryRunTaskJobLogByCondition(@Param("param")RunTaskJobLogDTO  param);
	
}

