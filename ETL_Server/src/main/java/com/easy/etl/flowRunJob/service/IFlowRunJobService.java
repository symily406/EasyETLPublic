package com.easy.etl.flowRunJob.service;

import java.util.List;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easy.etl.flowRunJob.dto.FlowRunJobDTO;
import com.easy.etl.flowRunJob.entity.FlowRunJob;
import com.easy.etl.flowRunJob.vo.FlowRunJobVo;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;

/**
 * 工作流运行JOB-服务类
 *
 * @author 邵勇
 * @time 2024-01-17
 */
public interface IFlowRunJobService extends IBaseService<FlowRunJob> {

    public FlowRunJob queryRunnerFlow(String taskId);

    public boolean saveOrUpdateFlowRunJob(FlowRunJob flowRunJob);

    IPage<FlowRunJobVo> queryFlowRunJobPage(IPage<FlowRunJobVo> page, FlowRunJobDTO param);

    List<FlowRunJobVo> queryFlowRunJobAll(FlowRunJobDTO param);
}

