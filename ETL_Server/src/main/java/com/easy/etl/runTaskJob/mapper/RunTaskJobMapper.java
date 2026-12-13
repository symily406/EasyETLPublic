package com.easy.etl.runTaskJob.mapper;

import java.util.List;

import com.easy.etl.runTaskJob.dto.RunTaskJobDTO;
import com.easy.etl.runTaskJob.entity.RunTaskJob;
import com.easy.etl.runTaskJob.vo.RunTaskJobVo;
import com.easy.etl.rabbitmq.task.TaskJobInfo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.spring.boot.ext.plugin.mybatis.mapper.MapperDao;

/**
 * 任务运行-接口
 *
 * @author 邵勇
 * @time 2024-01-17
 */
@Mapper
public interface RunTaskJobMapper extends MapperDao<RunTaskJob> {

    List<RunTaskJobVo> queryRunTaskJobPage(IPage<RunTaskJobVo> page, @Param("param") RunTaskJobDTO param);

    List<RunTaskJobVo> queryRunTaskJobAll(@Param("param") RunTaskJobDTO param);

    RunTaskJobVo queryRunTaskJobByCondition(@Param("param") RunTaskJobDTO param);
    
    List<RunTaskJobVo> queryRunTaskJob(@Param("param") RunTaskJobDTO param);

    List<TaskJobInfo> queryTaskJobInfo(int limitSize);

    List<RunTaskJobVo> queryLastRunTaskJob(@Param("taskIds") List<String> taskIds);

    List<RunTaskJobVo> queryTaskJobByTaskId(@Param("taskId") String taskId, @Param("day") String day);

}

