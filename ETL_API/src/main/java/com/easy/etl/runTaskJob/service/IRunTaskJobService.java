package com.easy.etl.runTaskJob.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easy.etl.runTaskJob.dto.RunTaskJobDTO;
import com.easy.etl.runTaskJob.entity.RunTaskJob;
import com.easy.etl.runTaskJob.vo.RunTaskJobVo;
import com.easy.etl.rabbitmq.task.TaskJobResult;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;

/**
 * 任务运行-服务类
 *
 * @author 邵勇
 * @time 2024-01-17
 */
public interface IRunTaskJobService extends IBaseService<RunTaskJob> {

    public RunTaskJob queryRunnerJob(String taskId);

    public boolean jobStop(List<String> jobIds);

    public boolean saveOrUpdateRunTaskJob(RunTaskJob runTaskJob);

    IPage<RunTaskJobVo> queryRunTaskJobPage(IPage<RunTaskJobVo> page, RunTaskJobDTO param);

    List<RunTaskJobVo> queryRunTaskJobAll(RunTaskJobDTO param);

    public RunTaskJobVo queryRunTaskJobByCondition(RunTaskJobDTO param);
    
    public List<RunTaskJobVo> queryRunTaskJob(RunTaskJobDTO param);

    public void taskAllot(String ip, int limitSize);

    public String queryJobResult(String jobId);

    public List<RunTaskJobVo> queryTaskJobByTaskId(String taskId);

    public List<RunTaskJobVo> removeTaskJobResult(String jobId, String taskId);

    public void saveJobResult(TaskJobResult result);

    public void taskPush();

}

