package com.easy.etl.scheduled;

import cn.hutool.core.date.DateUtil;
import cn.hutool.http.HttpUtil;
import com.easy.etl.client.nomad.Client;
import com.easy.etl.client.nomad.NomadClientManager;
import com.easy.etl.client.nomad.holder.NomadBatchStatusFetcherHolder;
import com.easy.etl.client.nomad.listener.INomadCallBack;
import com.easy.etl.client.nomad.listener.NomadBatchStatusFetcher;
import com.easy.etl.client.nomad.listener.NomadGlobalEventListener;
import com.easy.etl.client.nomad.model.Job;
import com.easy.etl.client.nomad.model.NomadEventResponse;
import com.easy.etl.common.conf.Store;
import com.easy.etl.common.db.em.DbEnum;
import com.easy.etl.common.db.kit.DbFactory;
import com.easy.etl.common.db.kit.DbInfo;
import com.easy.etl.common.db.kit.DbKit;
import com.easy.etl.core.callback.ICallBack;
import com.easy.etl.core.constant.GlobalConstant;
import com.easy.etl.core.init.Config;
import com.easy.etl.core.thread.ThreadCore;
import com.easy.etl.datax.model.PreScriptContent;
import com.easy.etl.em.*;
import com.easy.etl.execute.entity.ExecuteJob;
import com.easy.etl.execute.service.IExecuteJobService;
import com.easy.etl.flink.FlinkDB;
import com.easy.etl.flink.em.FlinkMethodEnum;
import com.easy.etl.flink.em.JobStatusEnum;
import com.easy.etl.flink.holder.FlinkDBHolder;
import com.easy.etl.flink.http.model.JobStatus;
import com.easy.etl.kill.entity.KillJob;
import com.easy.etl.kill.service.IKillJobService;
import com.easy.etl.kill.vo.KillJobVO;
import com.easy.etl.machine.model.Sys;
import com.easy.etl.rabbitmq.task.TaskJobInfo;
import com.easy.etl.rabbitmq.task.TaskJobResult;
import com.easy.etl.redis.RedisConfigReader;
import com.easy.etl.redis.stream.service.RedisStreamService;
import com.easy.etl.store.IStoreClient;
import com.easy.etl.store.StorePools;
import com.easy.etl.utils.JobUtils;
import com.spring.boot.ext.kit.DataMap;
import com.spring.boot.ext.kit.jackson.JsonKit;
import org.apache.avro.data.Json;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import jakarta.annotation.PreDestroy;
import jakarta.annotation.Resource;

import javax.sql.DataSource;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

@Service
public class TaskHandler implements ICallBack, INomadCallBack {
    private static final Logger LOG = LoggerFactory.getLogger(TaskHandler.class);
    @Resource
    private RedisStreamService redisStreamService;
    @Resource
    private RedisConfigReader redisConfigReader;
    @Resource
    private IExecuteJobService executeJobService;
    @Resource
    private IKillJobService killJobService;
    private IStoreClient storeClient;

    ConcurrentHashMap<String, ExecuteJob> jobMap = new ConcurrentHashMap<>();

    private Client client;
    private FlinkDB flinkDB;

    public TaskHandler() {
        super();
    }

    /**
     * 应用关闭时释放所有 Nomad 客户端的连接池与调度线程
     */
    @PreDestroy
    public void destroy() {
        NomadClientManager.destroy();
        NomadBatchStatusFetcherHolder.clear();
        FlinkDBHolder.clear();
    }

    private String getScriptContent(ExecuteJob executeJob) {
        Store store = new Store();
        BeanUtils.copyProperties(executeJob, store);
        storeClient = StorePools.getStoreClient(store);
        String content = storeClient.getFileContent(executeJob.getBucketName(), executeJob.getStoreKey());
        return content;
    }

    /**
     * flink获取任务状态
     */
    @Scheduled(cron = GlobalConstant.jobFlinkStatusHandlerCorn)
    public void flinkStatus() {
        if (!Config.isExecuteMaster) {
            return;
        }
        List<ExecuteJob> runs = executeJobService.queryExecuteJob(null,
                Arrays.asList(
                        WorkSpaceTypeEnum.FLINK_SQL.getType()
                ),
                Arrays.asList(
                        TaskStatusEnum.RUN.getStatus(),
                        TaskStatusEnum.TO_BE_START.getStatus(),
                        TaskStatusEnum.RESTARTING.getStatus(),
                        TaskStatusEnum.SUSPENDED.getStatus(),
                        TaskStatusEnum.RECONCILING.getStatus()
                ), null);
        if (!ObjectUtils.isEmpty(runs)) {
            Map<String, List<ExecuteJob>> groupBy = runs.stream().collect(Collectors.groupingBy(ExecuteJob::getJobmanagerRest));
            List<JobStatus> jobStatuses = new ArrayList<>();
            for (Map.Entry<String, List<ExecuteJob>> entry : groupBy.entrySet()) {
                jobStatuses.addAll(FlinkDB.fetchJobStatuses(entry.getKey()));
            }
            for (ExecuteJob job : runs) {
                JobStatus jobStatus = jobStatuses.stream().filter(v -> v.getJobId().equals(job.getApplicationId())).findFirst().orElse(null);
                handleJobStatus(job, jobStatus);
            }
        }
    }

    private void handleJobStatus(ExecuteJob job, JobStatus jobStatus) {
        if (ObjectUtils.isEmpty(jobStatus)) {
            LOG.info("任务编号:" + job.getJobId() + ",在集群" + job.getJobmanagerRest() + "中找不到任务,状态设为运行失败");
            executeJobService.updateTaskStatus(job.getJobId(), job.getApplicationId(), TaskStatusEnum.FAIL.getStatus(), null, MessagePushEnum.TO_BE_PUSHED.getStatus());
            return;
        }
        if (JobStatusEnum.fromStatus(jobStatus.getJobState().getCode()).getStatus() == TaskStatusEnum.getTaskStatusEnum(job.getStatus()).getStatus()) {
            LOG.info("任务编号:" + job.getJobId() + ",历史状态:" + TaskStatusEnum.getTaskStatusEnum(job.getStatus()).getDesc() + ",本次状态:" + JobStatusEnum.fromStatus(jobStatus.getJobState().getCode()).getDesc() + ",状态一至不需更改");
            return;
        }
        LOG.info("任务编号:" + job.getJobId() + ",历史状态:" + TaskStatusEnum.getTaskStatusEnum(job.getStatus()).getDesc() + ",本次状态:" + JobStatusEnum.fromStatus(jobStatus.getJobState().getCode()).getDesc() + ",状态改变");
        executeJobService.updateTaskStatus(job.getJobId(), job.getApplicationId(), JobStatusEnum.fromStatus(jobStatus.getJobState().getCode()).getStatus(), null, MessagePushEnum.TO_BE_PUSHED.getStatus());
    }


    /**
     * Nomad获取任务状态
     */
    @Scheduled(cron = GlobalConstant.jobNomadStatusHandlerCorn)
    public void batchNomadStatus() {
        if (!Config.isExecuteMaster) {
            return;
        }
        List<ExecuteJob> runs = executeJobService.queryExecuteJob(null,
                Arrays.asList(
                        WorkSpaceTypeEnum.SYNC.getType(),
                        WorkSpaceTypeEnum.SPARK_SQL.getType(),
                        WorkSpaceTypeEnum.SQL.getType(),
                        WorkSpaceTypeEnum.WORKFLOW.getType(),
                        WorkSpaceTypeEnum.DB_METADATA.getType(),
                        WorkSpaceTypeEnum.ICEBERG_MAINTENANC.getType()
                ),
                Arrays.asList(TaskStatusEnum.RUN.getStatus()), null);
        if (!ObjectUtils.isEmpty(runs)) {
            runs.removeIf(v -> v.getTaskType() == WorkSpaceTypeEnum.FLINK_SQL.getType());
            if (!ObjectUtils.isEmpty(runs)) {
                Map<String, List<ExecuteJob>> groupBy = runs.stream().collect(Collectors.groupingBy(ExecuteJob::getNomadAddress));
                for (Map.Entry<String, List<ExecuteJob>> entry : groupBy.entrySet()) {
                    List<ExecuteJob> jobs = entry.getValue();
                    NomadBatchStatusFetcher fetcher = NomadBatchStatusFetcherHolder.getFetcher(entry.getKey(), jobs.get(0).getToken(), jobs.get(0).getNamespace());
                    List<Job> nomadJobs = jobs.stream().map(v -> {
                        Job job = new Job();
                        job.setJobId(v.getJobId());
                        job.setNamespace(v.getNamespace());
                        return job;
                    }).collect(Collectors.toList());
                    List<Job> jobStatus = fetcher.batchGetJobStatus(nomadJobs);
                    for (Job job : jobStatus) {
                        handleJobStatus(job.getJobId(), job.getId(), job.getCreateTime(), job.getStatus());
                    }
                }
            }
        }
    }

    private Client getClient(String nomadAddress, String token) {
        return NomadClientManager.getClient(nomadAddress, token, this);
    }

    private FlinkDB getFlinkDB(String jdbcUrl) {
        return FlinkDBHolder.getFlinkDB(jdbcUrl);
    }

    @Scheduled(cron = GlobalConstant.jobHandlerCorn)
    public void run() {
        if (!Config.isExecuteMaster) {
            return;
        }
        List<ExecuteJob> list = executeJobService.queryExecuteJob(null,
                Arrays.asList(
                        WorkSpaceTypeEnum.SYNC.getType(),
                        WorkSpaceTypeEnum.SPARK_SQL.getType(),
                        WorkSpaceTypeEnum.SQL.getType(),
                        WorkSpaceTypeEnum.WORKFLOW.getType(),
                        WorkSpaceTypeEnum.FLINK_SQL.getType(),
                        WorkSpaceTypeEnum.DB_METADATA.getType(),
                        WorkSpaceTypeEnum.ICEBERG_MAINTENANC.getType()
                ),
                Arrays.asList(TaskStatusEnum.TO_BE_EXECUTED.getStatus()), null);
        if (!ObjectUtils.isEmpty(list)) {
            for (ExecuteJob job : list) {
                TaskJobInfo taskJobInfo = JsonKit.parseObject(getScriptContent(job), TaskJobInfo.class);
                taskJobInfo.setJobId(job.getJobId());
                if (StringUtils.isEmpty(taskJobInfo.getJobServer())) {
                    LOG.info("任务编号:" + job.getJobId() + ",没有任务脚本地址");
                    completed(job.getJobId(), null, TaskStatusEnum.FAIL.getDesc() + ",错误信息:没有任务脚本地址", null, TaskStatusEnum.FAIL.getStatus(), new Date(), 0l);
                    return;
                }
                try {
                    executePreScriptContent(taskJobInfo);
                    switch (ExecuteTaskTypeEnum.getExecuteTaskType(taskJobInfo.getTaskType())) {
                        case SYNC://数据集成
                            client = getClient(job.getNomadAddress(), job.getToken());
                            client.submit(JobUtils.syncNomadJob(taskJobInfo));
                            break;
                        case SPARK_SQL://脚本
                        case SQL://脚本
                            client = getClient(job.getNomadAddress(), job.getToken());
                            taskJobInfo.setRedis(redisConfigReader.getRedis());
                            client.submit(JobUtils.sqlNomadJob(taskJobInfo));
                            break;
                        case FLINK_SQL:
                            String sqlContent = HttpUtil.get(taskJobInfo.getJobServer(), 30000);
                            TaskJobInfo jobInfo = JsonKit.parseObject(sqlContent, TaskJobInfo.class);
                            flinkDB = getFlinkDB(jobInfo.getJdbcUrl());
                            LOG.info("Flink执行的脚本:" + jobInfo.toString());
                            job.setApplicationId(flinkDB.execute(jobInfo.getSqls()));
                            executeJobService.updateTaskStatus(job.getJobId(), job.getApplicationId(), TaskStatusEnum.RUN.getStatus(), null, MessagePushEnum.TO_BE_PUSHED.getStatus());
                            LOG.info("Flink提交完成，jobId:{},applicationId:{}", job.getJobId(), job.getApplicationId());
                            JobStatus jobStatus = FlinkDB.fetchJobStatuse(job.getJobmanagerRest(), job.getApplicationId());
                            handleJobStatus(job, jobStatus);
                        case DB_METADATA:
                        case ICEBERG_MAINTENANC:
                            client = getClient(job.getNomadAddress(), job.getToken());
                            taskJobInfo.setRedis(redisConfigReader.getRedis());
                            client.submit(JobUtils.generalNomadJob(taskJobInfo));
                            break;
                    }
                    ThreadCore.increment();
                } catch (Exception e) {
                    executeJobService.updateTaskStatus(job.getJobId(), job.getApplicationId(), TaskStatusEnum.FAIL.getStatus(), null, MessagePushEnum.PUSHED.getStatus());
                    TaskJobResult taskJobResult = new TaskJobResult();
                    taskJobResult.setJobId(job.getJobId());
                    taskJobResult.setApplicationId(job.getApplicationId());
                    taskJobResult.setMessage(TaskStatusEnum.FAIL.getDesc().concat(",错误信息: ").concat(e.toString()));
                    taskJobResult.setStatus(TaskStatusEnum.FAIL.getStatus());
                    taskJobResult.setExecuteIp(Config.computerIp);
                    redisStreamService.send(GlobalConstant.streamResultkey, taskJobResult);
                    e.printStackTrace();
                }
            }
        }
        List<KillJobVO> killJobs = killJobService.queryKillJobAll(null);
        if (!ObjectUtils.isEmpty(killJobs)) {
            for (KillJobVO job : killJobs) {
                switch (WorkSpaceTypeEnum.getWorkSpaceTypeEnum(job.getTaskType())) {
                    case FLINK_SQL:
                        String savepointPath = FlinkDB.stop(FlinkMethodEnum.getFlinkMethodEnum(job.getExecutionMethod()), job.getJobmanagerRest(), job.getApplicationId());
                        executeJobService.updateTaskStatus(job.getJobId(), job.getApplicationId(), TaskStatusEnum.TASK_STOP.getStatus(), savepointPath, MessagePushEnum.TO_BE_PUSHED.getStatus());
                        break;
                    default:
                        client = getClient(job.getNomadAddress(), job.getToken());
                        client.stopJob(job.getJobId(), job.getNamespace());
                        executeJobService.updateTaskStatus(job.getJobId(), job.getApplicationId(), TaskStatusEnum.TASK_STOP.getStatus(), null, MessagePushEnum.TO_BE_PUSHED.getStatus());
                }
                killJobService.updateStatus(job.getJobId(), TaskStatusEnum.TASK_STOP.getStatus());
            }
        }
        List<ExecuteJob> runs = executeJobService.queryExecuteJob(null,
                Arrays.asList(
                        WorkSpaceTypeEnum.SYNC.getType(),
                        WorkSpaceTypeEnum.SPARK_SQL.getType(),
                        WorkSpaceTypeEnum.SQL.getType(),
                        WorkSpaceTypeEnum.WORKFLOW.getType(),
                        WorkSpaceTypeEnum.FLINK_SQL.getType(),
                        WorkSpaceTypeEnum.DB_METADATA.getType(),
                        WorkSpaceTypeEnum.ICEBERG_MAINTENANC.getType()
                ),
                null, MessagePushEnum.TO_BE_PUSHED);
        if (!ObjectUtils.isEmpty(runs)) {
            for (ExecuteJob executeJob : runs) {
                if (executeJob.getTaskType() != WorkSpaceTypeEnum.FLINK_SQL.getType()) {
                    NomadGlobalEventListener.getInstance(executeJob.getNomadAddress(), executeJob.getToken(), executeJob.getNamespace(), this);
                    jobMap.putIfAbsent(executeJob.getJobId(), executeJob);
                }
                Date startTime = Date.from(executeJob.getAddTime().atZone(ZoneId.systemDefault()).toInstant());
                Date complateTime = new Date();
                long timer = complateTime.getTime() - startTime.getTime();
                TaskJobResult taskJobResult = null;
                TaskStatusEnum taskStatusEnum = TaskStatusEnum.getTaskStatusEnum(executeJob.getStatus());
                switch (taskStatusEnum) {
                    case ACCEPTED:
                        taskJobResult = new TaskJobResult();
                        taskJobResult.setJobId(executeJob.getJobId());
                        taskJobResult.setApplicationId(executeJob.getApplicationId());
                        taskJobResult.setMessage(String.format("%s,执行服务器:%s", TaskStatusEnum.ACCEPTED.getDesc(), Config.computerIp));
                        taskJobResult.setStatus(TaskStatusEnum.ACCEPTED.getStatus());
                        taskJobResult.setStartDate(startTime);
                        taskJobResult.setExecuteIp(Config.computerIp);
                        String sendMessage = JsonKit.toJsonString(taskJobResult);
                        redisStreamService.send(GlobalConstant.streamResultkey, taskJobResult);
                        LOG.info("{}：{}", TaskStatusEnum.ACCEPTED.getDesc(), sendMessage);
                        break;
                    case RUN:
                    case TO_BE_START:
                    case RESTARTING:
                    case SUSPENDED:
                    case RECONCILING:
                        switch (WorkSpaceTypeEnum.getWorkSpaceTypeEnum(executeJob.getTaskType())) {
                            case SYNC:
                                break;
                            case SPARK_SQL:
                            case SQL:
                            case WORKFLOW:
                            case DB_METADATA:
                            case ICEBERG_MAINTENANC:
                                taskJobResult = new TaskJobResult();
                                taskJobResult.setJobId(executeJob.getJobId());
                                taskJobResult.setApplicationId(executeJob.getApplicationId());
                                taskJobResult.setMessage(TaskStatusEnum.RUN.getDesc());
                                taskJobResult.setStatus(TaskStatusEnum.RUN.getStatus());
                                taskJobResult.setStartDate(startTime);
                                taskJobResult.setExecuteIp(Config.computerIp);
                                redisStreamService.send(GlobalConstant.streamResultkey, taskJobResult);
                                LOG.info("{}：{}", TaskStatusEnum.RUN.getDesc(), JsonKit.toJsonString(taskJobResult));
                                break;
                            case FLINK_SQL:
                                taskJobResult = new TaskJobResult();
                                taskJobResult.setJobId(executeJob.getJobId());
                                taskJobResult.setApplicationId(executeJob.getApplicationId());
                                taskJobResult.setMessage(TaskStatusEnum.RUN.getDesc());
                                taskJobResult.setStatus(TaskStatusEnum.RUN.getStatus());
                                taskJobResult.setStartDate(startTime);
                                taskJobResult.setExecuteIp(Config.computerIp);
                                taskJobResult.setApplicationId(executeJob.getApplicationId());
                                redisStreamService.send(GlobalConstant.streamResultkey, taskJobResult);
                                LOG.info("{}：{}", taskStatusEnum.getDesc(), JsonKit.toJsonString(taskJobResult));
                                if (FlinkMethodEnum.getFlinkMethodEnum(executeJob.getExecutionMethod()) == FlinkMethodEnum.STREAMING) {
                                    executeJobService.updateTaskMessagePush(executeJob.getJobId(), MessagePushEnum.PUSHED.getStatus());
                                }
                                break;
                        }
                        break;
                    case SUCCED:
                        ThreadCore.decrement();
                        taskJobResult = new TaskJobResult();
                        taskJobResult.setJobId(executeJob.getJobId());
                        taskJobResult.setApplicationId(executeJob.getApplicationId());
                        taskJobResult.setMessage(TaskStatusEnum.SUCCED.getDesc());
                        taskJobResult.setStatus(TaskStatusEnum.SUCCED.getStatus());
                        taskJobResult.setStartDate(startTime);
                        taskJobResult.setEndDate(complateTime);
                        taskJobResult.setExecuteIp(Config.computerIp);
                        taskJobResult.setApplicationId(executeJob.getApplicationId());
                        taskJobResult.setTimer(timer);
                        redisStreamService.send(GlobalConstant.streamResultkey, taskJobResult);
                        LOG.info("{}：{}", TaskStatusEnum.SUCCED.getDesc(), JsonKit.toJsonString(taskJobResult));
                        executeJobService.updateTaskMessagePush(executeJob.getJobId(), MessagePushEnum.PUSHED.getStatus());
                        break;
                    case FAIL:
                        ThreadCore.decrement();
                        taskJobResult = new TaskJobResult();
                        taskJobResult.setJobId(executeJob.getJobId());
                        taskJobResult.setApplicationId(executeJob.getApplicationId());
                        taskJobResult.setMessage(TaskStatusEnum.FAIL.getDesc());
                        taskJobResult.setStatus(TaskStatusEnum.FAIL.getStatus());
                        taskJobResult.setStartDate(startTime);
                        taskJobResult.setEndDate(complateTime);
                        taskJobResult.setExecuteIp(Config.computerIp);
                        taskJobResult.setApplicationId(executeJob.getApplicationId());
                        taskJobResult.setTimer(timer);
                        redisStreamService.send(GlobalConstant.streamResultkey, taskJobResult);
                        LOG.info("{}：{}", TaskStatusEnum.FAIL.getDesc(), JsonKit.toJsonString(taskJobResult));
                        executeJobService.updateTaskMessagePush(executeJob.getJobId(), MessagePushEnum.PUSHED.getStatus());
                        break;
                    case TASK_STOP:
                        ThreadCore.decrement();
                        taskJobResult = new TaskJobResult();
                        taskJobResult.setJobId(executeJob.getJobId());
                        taskJobResult.setApplicationId(executeJob.getApplicationId());
                        taskJobResult.setMessage(TaskStatusEnum.TASK_STOP.getDesc());
                        taskJobResult.setStatus(TaskStatusEnum.TASK_STOP.getStatus());
                        taskJobResult.setStartDate(startTime);
                        taskJobResult.setEndDate(complateTime);
                        taskJobResult.setExecuteIp(Config.computerIp);
                        taskJobResult.setApplicationId(executeJob.getApplicationId());
                        taskJobResult.setTimer(timer);
                        taskJobResult.setSavepointPath(executeJob.getSavepointPath());
                        redisStreamService.send(GlobalConstant.streamResultkey, taskJobResult);
                        LOG.info("{}：{}", TaskStatusEnum.TASK_STOP.getDesc(), JsonKit.toJsonString(taskJobResult));
                        executeJobService.updateTaskMessagePush(executeJob.getJobId(), MessagePushEnum.PUSHED.getStatus());
                        break;
                }
            }
        }
    }

    private void executePreScriptContent(TaskJobInfo taskInfo) throws Exception {
        if (StringUtils.isNotBlank(taskInfo.getPreScriptContent())) {
            PreScriptContent preScriptContent = JsonKit.parseObject(taskInfo.getPreScriptContent(), PreScriptContent.class);
            DbInfo dbInfo = new DbInfo();
            BeanUtils.copyProperties(preScriptContent, dbInfo);
            try {
                switch (DbEnum.getBySourceTypeCode(preScriptContent.getSourceTypeCode())) {
                    case SPARK:
                    case HIVE:
                        DataSource ds = DbFactory.getDataSource(dbInfo);
                        DbKit.use(ds, dbInfo.getJdbcDrive()).execute(preScriptContent.getScript());
                        break;
                }
            } catch (Exception e) {
                DbFactory.destroyDataSource(dbInfo);
                throw new Exception("创建分区失败:" + e.getMessage());
            }
        }
    }

    @Override
    public void start(String jobId, String applicationId, String message, int status, Date time) {
        try {
            executeJobService.updateTaskStatus(jobId, applicationId, status, null, MessagePushEnum.TO_BE_PUSHED.getStatus());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void stop(String jobId, String applicationId, String message, int status, Date time, long timer) {

    }

    @Override
    public void completed(String jobId, String applicationId, String message, String result, int status, Date time, long timer) {
        try {
            executeJobService.updateTaskStatus(jobId, applicationId, status, null, MessagePushEnum.TO_BE_PUSHED.getStatus());
        } catch (Exception e) {
            LOG.error("发送任务结果时发生异常，任务ID: {}", jobId, e);
        }
    }

    @Override
    public void accept(NomadEventResponse response) {
        for (NomadEventResponse.NomadEvent event : response.getEvents()) {
            NomadEventResponse.Allocation alloc = event.getPayload().getAllocation();

            String jobId = alloc.getJobID();
            String status = alloc.getClientStatus();
            String description = alloc.getClientDescription();
            LOG.info("任务 [" + jobId + "] 当前状态: " + status + " (" + description + ")任务创建时间" + alloc.getCreateTime());
            ExecuteJob executeJob = jobMap.get(jobId);
            if (ObjectUtils.isEmpty(executeJob)) {
                continue;
            }
            handleJobStatus(executeJob.getJobId(), executeJob.getApplicationId(), alloc.getCreateTime(), status);
        }
    }

    public void handleJobStatus(String jobId, String applicationId, Long createTime, String status) {
        if (StringUtils.isEmpty(jobId)) {
            return;
        }
        switch (NomadStatusEnum.getNomadStatusEnum(status)) {
            case DEAD:
                jobMap.remove(jobId);
                executeJobService.updateTaskStatus(jobId, applicationId, TaskStatusEnum.SUCCED.getStatus(), null, MessagePushEnum.TO_BE_PUSHED.getStatus());
                break;
            case COMPLETE:
                jobMap.remove(jobId);
                executeJobService.updateTaskStatus(jobId, applicationId, TaskStatusEnum.SUCCED.getStatus(), null, MessagePushEnum.TO_BE_PUSHED.getStatus());
                break;
            case FAILED:
                jobMap.remove(jobId);
                executeJobService.updateTaskStatus(jobId, applicationId, TaskStatusEnum.FAIL.getStatus(), null, MessagePushEnum.TO_BE_PUSHED.getStatus());
                break;
            case PAUSED:
            case DEAD_STOPPED:
                jobMap.remove(jobId);
                executeJobService.updateTaskStatus(jobId, applicationId, TaskStatusEnum.TASK_STOP.getStatus(), null, MessagePushEnum.TO_BE_PUSHED.getStatus());
                break;
            case UNKNOWN:
                jobMap.remove(jobId);
                executeJobService.updateTaskStatus(jobId, applicationId, TaskStatusEnum.FAIL.getStatus(), null, MessagePushEnum.TO_BE_PUSHED.getStatus());
                break;
        }
    }
}
