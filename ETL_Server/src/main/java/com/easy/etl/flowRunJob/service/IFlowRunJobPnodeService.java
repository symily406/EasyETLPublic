package com.easy.etl.flowRunJob.service;

import java.util.List;

import com.easy.etl.flowRunJob.dto.FlowRunJobPnodeDTO;
import com.easy.etl.flowRunJob.entity.FlowRunJobPnode;
import com.easy.etl.flowRunJob.vo.FlowRunJobPnodeVo;
import com.spring.boot.ext.plugin.mybatis.service.IBaseService;

/**
 * 工作流运行依懒node-服务类
 * @author 邵勇
 * @time 2024-01-17
 */
public interface  IFlowRunJobPnodeService extends IBaseService<FlowRunJobPnode> {

	public boolean saveOrUpdateFlowRunJobPnode(FlowRunJobPnode flowRunJobPnode);

	List<FlowRunJobPnodeVo> queryFlowRunJobPnodeAll(FlowRunJobPnodeDTO param);

}

