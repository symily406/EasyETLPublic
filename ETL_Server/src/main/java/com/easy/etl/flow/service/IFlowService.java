package com.easy.etl.flow.service;

import com.easy.etl.flowRunJob.entity.FlowRunJobNode;
import com.easy.system.taskSchedule.entity.TaskSchedule;

import java.util.List;

public interface IFlowService {

    List<String> stopTaskFlow(List<String> flowRunJoBIds);

    void run(TaskSchedule taskSchedule);

    void flowJobAddTask();

    void flowJobAddRunJob();

    void updateFlowTaskStatus(String flowRunJobId, String flowJobId, String executeNodeId, String jobRunNodeId, int status);

    void dealWithFlowTaskStatus();
}

