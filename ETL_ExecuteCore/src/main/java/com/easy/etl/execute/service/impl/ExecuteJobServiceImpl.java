package com.easy.etl.execute.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.easy.etl.core.init.Config;
import com.easy.etl.em.MessagePushEnum;
import com.easy.etl.em.MonitorEnum;
import com.easy.etl.em.TaskStatusEnum;
import com.easy.etl.execute.entity.ExecuteJob;
import com.easy.etl.execute.mapper.ExecuteJobMapper;
import com.easy.etl.execute.service.IExecuteJobService;
import com.easy.etl.flink.em.JobEventTypeEnum;
import com.easy.etl.flink.em.JobStatusEnum;
import com.easy.etl.flink.model.api.FlinkJobStatus;
import com.easy.etl.flink.model.event.FlinkJobEvent;
import com.spring.boot.ext.kit.jackson.JsonKit;
import com.spring.boot.ext.plugin.mybatis.service.impl.BaseServiceImpl;
import org.apache.arrow.flatbuf.Int;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 执行器任务服务实现类
 */
@Service
public class ExecuteJobServiceImpl extends BaseServiceImpl<ExecuteJobMapper, ExecuteJob> implements IExecuteJobService {

    @Override
    public void saveOrupdate(ExecuteJob executeJob) {
        executeJob.setStatus(TaskStatusEnum.TO_BE_EXECUTED.getStatus());
        executeJob.setIsMonitor(MonitorEnum.START.getStatus());
        executeJob.setIp(Config.computerIp);
        executeJob.setAddTime(LocalDateTime.now());
        executeJob.setMessagePush(0);
        saveOrUpdate(executeJob);
    }

    @Override
    public List<ExecuteJob> queryExecuteJob(String ip, List<Integer> taskTypes, List<Integer> status, MessagePushEnum messagePushEnum) {
        LambdaQueryWrapper<ExecuteJob> queryWrapper = new LambdaQueryWrapper<ExecuteJob>();
        if (!ObjectUtils.isEmpty(status)) {
            queryWrapper.in(ExecuteJob::getStatus, status);
        }
        if (!ObjectUtils.isEmpty(messagePushEnum)) {
            queryWrapper.eq(ExecuteJob::getMessagePush, messagePushEnum.getStatus());
        }

        if (StringUtils.isNotBlank(ip)) {
            queryWrapper.eq(ExecuteJob::getIp, ip);
        }
        if (!ObjectUtils.isEmpty(taskTypes)) {
            queryWrapper.in(ExecuteJob::getTaskType, taskTypes);
        }
        List<ExecuteJob> executeJobs = baseMapper.selectList(queryWrapper);
        return Optional.of(executeJobs).orElse(new ArrayList<>());
    }

    @Override
    public void updateTaskStatus(String jobId, String applicationId, int status, String savepointPath, int messagePush) {
        LambdaUpdateWrapper<ExecuteJob> queryWrapper = new LambdaUpdateWrapper<ExecuteJob>();
        queryWrapper.eq(ExecuteJob::getJobId, jobId);

        queryWrapper.set(ExecuteJob::getMessagePush, messagePush);
        queryWrapper.set(ExecuteJob::getStatus, status);
        if (StringUtils.isNotBlank(savepointPath)) {
            queryWrapper.set(ExecuteJob::getSavepointPath, savepointPath);
        }

        switch (TaskStatusEnum.getTaskStatusEnum(status)) {
            case SUCCED:
                queryWrapper.set(ExecuteJob::getCompletionTime, LocalDateTime.now());
                break;
            default:
                queryWrapper.set(ExecuteJob::getApplicationId, applicationId);
        }
        baseMapper.update(null, queryWrapper);
    }

    @Override
    public void updateFlinkTaskStatus(FlinkJobEvent flinkJobEvent) {
        if (ObjectUtils.isEmpty(flinkJobEvent.getNewStatus())) {
            return;
        }
        TaskStatusEnum taskStatusEnum = JobStatusEnum.fromStatus(flinkJobEvent.getNewStatus().getStatus());
        baseMapper.update(null,
                new LambdaUpdateWrapper<ExecuteJob>()
                        .eq(ExecuteJob::getApplicationId, flinkJobEvent.getJobId())
                        .set(ExecuteJob::getCompletionTime, LocalDateTime.now())
                        .set(ExecuteJob::getMessagePush, MessagePushEnum.TO_BE_PUSHED.getStatus())
                        .set(ExecuteJob::getStatus, taskStatusEnum.getStatus())
        );
    }

    @Override
    public ExecuteJob getExecuteJob(String jobId) {
        return baseMapper.selectOne(
                new LambdaQueryWrapper<ExecuteJob>()
                        .eq(ExecuteJob::getApplicationId, jobId)
                ,
                false
        );
    }

    @Override
    public void updateTaskMessagePush(String jobId, int messagePush) {
        baseMapper.update(null,
                new LambdaUpdateWrapper<ExecuteJob>()
                        .eq(ExecuteJob::getJobId, jobId)
                        .set(ExecuteJob::getMessagePush, messagePush)
        );
    }

}
