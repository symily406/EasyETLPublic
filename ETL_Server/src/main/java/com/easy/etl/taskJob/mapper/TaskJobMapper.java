package com.easy.etl.taskJob.mapper;

import java.util.List;

import com.easy.etl.taskJob.dto.TaskJobDTO;
import com.easy.etl.taskJob.entity.TaskJob;
import com.easy.etl.taskJob.vo.TaskJobVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;

/**
 * 待运行任务-接口
 * @author 邵勇
 * @time 2024-01-17
 */
@Mapper
public interface TaskJobMapper extends MapperDao<TaskJob> {

	List<TaskJobVo> queryTaskJobPage(IPage<TaskJobVo> page, @Param("param") TaskJobDTO param);

	List<TaskJobVo> queryTaskJobAll(@Param("param")TaskJobDTO  param);

	List<TaskJobVo> queryJobDisableNum(@Param("param")TaskJobDTO  param);
}

