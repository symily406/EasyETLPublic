package com.easy.etl.execute.service;

import com.easy.etl.em.MessagePushEnum;
import com.easy.etl.em.TaskStatusEnum;
import com.easy.etl.execute.entity.ExecuteJob;
import com.easy.etl.flink.model.event.FlinkJobEvent;
import com.easy.etl.rabbitmq.task.TaskJobInfo;

import java.util.List;

public interface IExecuteJobService {
    public void saveOrupdate(ExecuteJob executeJob);

    public List<ExecuteJob> queryExecuteJob(String ip, List<Integer> taskTypes, List<Integer> status, MessagePushEnum messagePushEnum);

    public void updateTaskStatus(String jobId,String applicationId, int status,String savepointPath,int messagePush);

    public void updateFlinkTaskStatus(FlinkJobEvent flinkJobEvent);

    public ExecuteJob getExecuteJob(String jobId);

    public void updateTaskMessagePush(String jobId, int messagePush);
}

