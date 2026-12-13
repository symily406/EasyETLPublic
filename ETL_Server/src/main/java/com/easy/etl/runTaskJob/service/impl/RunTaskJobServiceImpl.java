package com.easy.etl.runTaskJob.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.crypto.SecureUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easy.etl.cache.CacheCore;
import com.easy.etl.common.db.model.ColumnInfo;
import com.easy.etl.common.db.model.TableInfo;
import com.easy.etl.conf.service.IConfService;
import com.easy.etl.conf.utils.ConfConvert;
import com.easy.etl.conf.vo.ConfVo;
import com.easy.etl.core.constant.GlobalCache;
import com.easy.etl.core.constant.GlobalConstant;
import com.easy.etl.core.init.Zk;
import com.easy.etl.dbSource.entity.DbSourceTable;
import com.easy.etl.dbSource.entity.DbSourceTableColumn;
import com.easy.etl.dbSource.mapper.DbSourceTableColumnMapper;
import com.easy.etl.dbSource.mapper.DbSourceTableMapper;
import com.easy.etl.em.*;
import com.easy.etl.execute.entity.ExecuteJob;
import com.easy.etl.flowRunJob.entity.FlowRunJobNode;
import com.easy.etl.flowRunJob.entity.FlowRunJobPnode;
import com.easy.etl.flowRunJob.mapper.FlowRunJobMapper;
import com.easy.etl.flowRunJob.mapper.FlowRunJobNodeMapper;
import com.easy.etl.flowRunJob.mapper.FlowRunJobPnodeMapper;
import com.easy.etl.kill.entity.KillJob;
import com.easy.etl.projectTask.entity.ProjectTaskFlinkSavepointPath;
import com.easy.etl.projectTask.mapper.ProjectTaskFlinkMapper;
import com.easy.etl.projectTask.mapper.ProjectTaskFlinkSavepointPathMapper;
import com.easy.etl.projectTaskFlow.mapper.FlowJobMapper;
import com.easy.etl.projectTaskFlow.mapper.FlowJobNodeMapper;
import com.easy.etl.projectTaskFlow.mapper.FlowJobPnodeMapper;
import com.easy.etl.rabbitmq.task.TaskJobInfo;
import com.easy.etl.rabbitmq.task.TaskJobResult;
import com.easy.etl.redis.stream.service.RedisStreamService;
import com.easy.etl.runTaskJob.dto.RunTaskJobDTO;
import com.easy.etl.runTaskJob.entity.RunTaskJob;
import com.easy.etl.runTaskJob.entity.RunTaskJobLog;
import com.easy.etl.runTaskJob.entity.RunTaskJobTime;
import com.easy.etl.runTaskJob.mapper.RunTaskJobLogMapper;
import com.easy.etl.runTaskJob.mapper.RunTaskJobMapper;
import com.easy.etl.runTaskJob.mapper.RunTaskJobTimeMapper;
import com.easy.etl.runTaskJob.service.IRunTaskJobService;
import com.easy.etl.runTaskJob.vo.RunTaskJobVo;
import com.easy.etl.store.IStoreClient;
import com.easy.etl.store.StorePools;
import com.easy.etl.utils.JobUtils;
import com.easy.run.cache.CacheManagement;
import com.spring.boot.ext.kit.jackson.JsonKit;
import com.spring.boot.ext.plugin.mybatis.service.impl.BaseServiceImpl;
import jakarta.annotation.Resource;
import org.apache.avro.data.Json;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.apache.commons.lang3.time.DateUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 任务运行-服务类
 *
 * @author 邵勇
 * @time 2024-01-17
 */
@Service
public class RunTaskJobServiceImpl extends BaseServiceImpl<RunTaskJobMapper, RunTaskJob> implements IRunTaskJobService {
    private static Logger log = LoggerFactory.getLogger("TASK_PUSH_INFO");
    @Autowired
    private RunTaskJobTimeMapper runTaskJobTimeMapper;

    @Autowired
    private RunTaskJobLogMapper runTaskJobLogMapper;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ProjectTaskFlinkSavepointPathMapper projectTaskFlinkSavepointPathMapper;

    @Autowired
    private ProjectTaskFlinkMapper projectTaskFlinkMapper;

    @Autowired
    private FlowRunJobNodeMapper flowRunJobNodeMapper;
    @Autowired
    private FlowRunJobPnodeMapper flowRunJobPnodeMapper;
    @Autowired
    private FlowRunJobMapper flowRunJobMapper;

    @Autowired
    private FlowJobNodeMapper flowJobNodeMapper;
    @Autowired
    private FlowJobPnodeMapper flowJobPnodeMapper;
    @Autowired
    private FlowJobMapper flowJobMapper;

    @Autowired
    private IConfService confService;

    @Autowired
    private RedisStreamService redisStreamService;
    @Autowired
    private DbSourceTableMapper dbSourceTableMapper;
    @Autowired
    private DbSourceTableColumnMapper dbSourceTableColumnMapper;

    @Override
    public RunTaskJob queryRunnerJob(String taskId) {
        LambdaQueryWrapper<RunTaskJob> queryJob = new LambdaQueryWrapper<>();
        queryJob.select(RunTaskJob::getTaskId, RunTaskJob::getJobId, RunTaskJob::getStatus, RunTaskJob::getHasResult, RunTaskJob::getEndTime);
        queryJob.eq(RunTaskJob::getTaskId, taskId);
        queryJob.in(RunTaskJob::getStatus,
                TaskStatusEnum.TO_BE_ALLOCATED.getStatus(),
                TaskStatusEnum.ACCEPTED.getStatus(),
                TaskStatusEnum.TO_BE_EXECUTED.getStatus(),
                TaskStatusEnum.RUN.getStatus(),
                TaskStatusEnum.WATE_TASK_STOP.getStatus(),
                TaskStatusEnum.TO_BE_START.getStatus(),
                TaskStatusEnum.RESTARTING.getStatus(),
                TaskStatusEnum.SUSPENDED.getStatus(),
                TaskStatusEnum.RECONCILING.getStatus()
        );
        queryJob.orderByDesc(RunTaskJob::getAddTime);
        List<RunTaskJob> jobs = baseMapper.selectList(queryJob);
        if (ObjectUtils.isEmpty(jobs)) {
            return null;
        }
        return jobs.get(0);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean jobStop(List<String> jobIds) {
        if (ObjectUtils.isEmpty(jobIds)) {
            return false;
        }
        List<RunTaskJob> runTaskJobs = baseMapper.selectList(
                new LambdaQueryWrapper<RunTaskJob>()
                        .in(RunTaskJob::getJobId, jobIds)
                        .notIn(RunTaskJob::getStatus, TaskStatusEnum.SUCCED.getStatus(), TaskStatusEnum.FAIL.getStatus(), TaskStatusEnum.WATE_TASK_STOP.getStatus(), TaskStatusEnum.TASK_STOP.getStatus())
        );
        if (ObjectUtils.isEmpty(runTaskJobs)) {
            return false;
        }
        for (RunTaskJob runTaskJob : runTaskJobs) {
            
            if (runTaskJob.getStatus() == TaskStatusEnum.TO_BE_ALLOCATED.getStatus()) {
                baseMapper.update(null,
                        new LambdaUpdateWrapper<RunTaskJob>()
                                .set(RunTaskJob::getStatus, TaskStatusEnum.TASK_STOP.getStatus())
                                .eq(RunTaskJob::getJobId, runTaskJob.getJobId())

                );
                RunTaskJobLog log = new RunTaskJobLog();
                log.setJobId(runTaskJob.getJobId());
                log.setTaskId(runTaskJob.getTaskId());
                log.setStatus(TaskStatusEnum.TASK_STOP.getStatus());
                log.setLogContent(TaskStatusEnum.TASK_STOP.getDesc());
                runTaskJobLogMapper.insert(log);
                continue;
            }
            baseMapper.update(null,
                    new LambdaUpdateWrapper<RunTaskJob>()
                            .set(RunTaskJob::getStatus, TaskStatusEnum.WATE_TASK_STOP.getStatus())
                            .eq(RunTaskJob::getJobId, runTaskJob.getJobId())

            );
            RunTaskJobLog log = new RunTaskJobLog();
            log.setJobId(runTaskJob.getJobId());
            log.setTaskId(runTaskJob.getTaskId());
            log.setStatus(TaskStatusEnum.WATE_TASK_STOP.getStatus());
            log.setLogContent(TaskStatusEnum.WATE_TASK_STOP.getDesc());
            runTaskJobLogMapper.insert(log);
            KillJob killJob = new KillJob();
            BeanUtils.copyProperties(runTaskJob, killJob);
            redisStreamService.send(GlobalConstant.streamKillkey, killJob);
        }
        return true;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean saveOrUpdateRunTaskJob(RunTaskJob runTaskJob) {
        runTaskJob.setTaskType(TaskTypeEnum.ROUTINE_TASK.getType());
        baseMapper.insert(runTaskJob);
        if (Integer.parseInt(runTaskJob.getWorkSpaceType()) == 2) {
            RunTaskJobLog log = new RunTaskJobLog();
            log.setJobId(runTaskJob.getJobId());
            log.setTaskId(runTaskJob.getTaskId());
            log.setStatus(runTaskJob.getStatus());
            log.setLogContent("执行的sql:" + runTaskJob.getScriptContent());
            runTaskJobLogMapper.insert(log);
        }
        RunTaskJobLog log = new RunTaskJobLog();
        log.setJobId(runTaskJob.getJobId());
        log.setTaskId(runTaskJob.getTaskId());
        log.setStatus(runTaskJob.getStatus());
        log.setLogContent("等待任务分配...");
        runTaskJobLogMapper.insert(log);
        return true;
    }

    @Override
    public IPage<RunTaskJobVo> queryRunTaskJobPage(IPage<RunTaskJobVo> page, RunTaskJobDTO param) {
        return page.setRecords(baseMapper.queryRunTaskJobPage(page, param));
    }

    @Override
    public List<RunTaskJobVo> queryRunTaskJobAll(RunTaskJobDTO param) {
        return baseMapper.queryRunTaskJobAll(param);
    }

    @Override
    public RunTaskJobVo queryRunTaskJobByCondition(RunTaskJobDTO param) {
        return baseMapper.queryRunTaskJobByCondition(param);
    }

    @Override
    public List<RunTaskJobVo> queryRunTaskJob(RunTaskJobDTO param) {
        return baseMapper.queryRunTaskJob(param);
    }

    @Override
    public String queryJobResult(String jobId) {
        return CacheManagement.getSqlResult(jobId);
    }

    @Override
    public List<RunTaskJobVo> queryTaskJobByTaskId(String taskId) {
        return baseMapper.queryTaskJobByTaskId(taskId, DateFormatUtils.format(new Date(), "yyyy-MM-dd"));
    }

    @Override
    public List<RunTaskJobVo> removeTaskJobResult(String jobId, String taskId) {
        baseMapper.update(null, new LambdaUpdateWrapper<RunTaskJob>()
                .eq(RunTaskJob::getJobId, jobId)
                .set(RunTaskJob::getCacheResult, 0)
        );
        CacheManagement.removeSqlResultById(jobId);
        return queryTaskJobByTaskId(taskId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveJobResult(TaskJobResult result) {
        RunTaskJob job = baseMapper.selectById(result.getJobId());
        if (ObjectUtils.isEmpty(job)) {
            return;
        }

        WorkSpaceTypeEnum workSpaceTypeEnum = WorkSpaceTypeEnum.getWorkSpaceTypeEnum(job.getWorkSpaceType());
        TaskStatusEnum taskStatusEnum = TaskStatusEnum.getTaskStatusEnum(result.getStatus());

        if ((workSpaceTypeEnum == WorkSpaceTypeEnum.SPARK_SQL || workSpaceTypeEnum == WorkSpaceTypeEnum.SQL) &&
                taskStatusEnum == TaskStatusEnum.SUCCED && job.getHasResult() == 1) {
            job.setCacheResult(1);
            job.setCacheExpirationTime(DateUtils.addMinutes(new Date(), GlobalCache.sqlResultExpirationTime));
        }
        job.setRunNum(job.getRunNum() + 1);
        job.setJobId(result.getJobId());
        job.setStatus(result.getStatus());
        job.setApplicationId(result.getApplicationId());
        if (ObjectUtil.isNotEmpty(result.getStartDate())) {
            job.setStartTime(result.getStartDate());
        }
        if (ObjectUtil.isNotEmpty(result.getEndDate())) {
            job.setEndTime(result.getEndDate());
        }
        if ( taskStatusEnum == TaskStatusEnum.SUCCED || taskStatusEnum == TaskStatusEnum.FAIL || taskStatusEnum == TaskStatusEnum.TASK_STOP) {
            job.setUsageTime(result.getTimer());
        }
        job.setIp(result.getExecuteIp());
        job.setIsHandle(HandleEnum.UNTREATED.getStatus());
        baseMapper.updateById(job);

        boolean update = true;
        RunTaskJobTime jobTime = runTaskJobTimeMapper.selectById(job.getJobId());
        if (jobTime == null) {
            update = false;
            jobTime = new RunTaskJobTime();
            jobTime.setJobId(job.getJobId());
        }
        if (ObjectUtil.isNotEmpty(result.getStartDate())) {
            jobTime.setStartTime(result.getStartDate());
        }
        if (ObjectUtil.isNotEmpty(result.getEndDate())) {
            jobTime.setEndTime(result.getEndDate());
        }
        if (ObjectUtil.isNotEmpty(result.getTimer())) {
            jobTime.setUsageTime(result.getTimer());
        }
        jobTime.setTaskId(job.getTaskId());
        if (update) {
            runTaskJobTimeMapper.updateById(jobTime);
        } else {
            runTaskJobTimeMapper.insert(jobTime);
        }
        RunTaskJobLog jobLog = new RunTaskJobLog();
        jobLog.setJobId(job.getJobId());
        jobLog.setTaskId(job.getTaskId());
        jobLog.setLogContent(result.getMessage());
        jobLog.setStatus(result.getStatus());
        runTaskJobLogMapper.insert(jobLog);
        if(workSpaceTypeEnum==WorkSpaceTypeEnum.DB_METADATA&&taskStatusEnum == TaskStatusEnum.RUN&&StringUtils.isNotBlank(result.getResult())){
            TableInfo tableInfo= JsonKit.parseObject(result.getResult(),TableInfo.class);
            String tableId= SecureUtil.md5(job.getTaskId()+tableInfo.getName());
            DbSourceTable dbSourceTable=new DbSourceTable();
            dbSourceTable.setTableId(tableId);
            dbSourceTable.setDbSourceId(job.getTaskId());
            dbSourceTable.setTableName(tableInfo.getName());
            dbSourceTable.setTableComment(tableInfo.getComment());
            dbSourceTable.setIsEffective(1);
            dbSourceTable.setIsDel(1);
            dbSourceTable.setCompanyId(job.getCompanyId());
            dbSourceTable.setOrgId(job.getOrgId());
            if(dbSourceTableMapper.selectCount(new LambdaQueryWrapper<DbSourceTable>().eq(DbSourceTable::getTableId,tableId))>0){
                dbSourceTableMapper.updateById(dbSourceTable);
            }else {
                dbSourceTableMapper.insert(dbSourceTable);
            }
            List<ColumnInfo> columns=tableInfo.getColumns();
            for (ColumnInfo columnInfo : columns) {
                if(StringUtils.isBlank(columnInfo.getColumnName())){
                    continue;
                }
                String columnId= SecureUtil.md5(tableId+columnInfo.getColumnName());
                DbSourceTableColumn dbSourceTableColumn=new DbSourceTableColumn();
                dbSourceTableColumn.setColumnId(columnId);
                dbSourceTableColumn.setTableId(tableId);
                dbSourceTableColumn.setDbSourceId(dbSourceTable.getDbSourceId());
                dbSourceTableColumn.setColumnName(columnInfo.getColumnName());
                dbSourceTableColumn.setColumnComment(columnInfo.getComment());
                dbSourceTableColumn.setColumnType(columnInfo.getColumnType());
                dbSourceTableColumn.setColumnLength(columnInfo.getColumnSize());
                dbSourceTableColumn.setColumnPoint(columnInfo.getPoint());
                dbSourceTableColumn.setIsPrimaryKey(columnInfo.getIsPrimaryKey());
                dbSourceTableColumn.setIsEffective(1);
                dbSourceTableColumn.setIsDel(1);
                dbSourceTableColumn.setCompanyId(job.getCompanyId());
                dbSourceTableColumn.setOrgId(job.getOrgId());
                dbSourceTableColumn.setShowOrder(columnInfo.getShowOrder());
                if(dbSourceTableColumnMapper.selectCount(new LambdaQueryWrapper<DbSourceTableColumn>().eq(DbSourceTableColumn::getColumnId,columnId))>0){
                    dbSourceTableColumnMapper.updateById(dbSourceTableColumn);
                }else {
                    dbSourceTableColumnMapper.insert(dbSourceTableColumn);
                }
            }

            return;
        }

        if (workSpaceTypeEnum == WorkSpaceTypeEnum.FLINK_SQL && StringUtils.isNotBlank(result.getSavepointPath())) {
            ProjectTaskFlinkSavepointPath projectTaskFlinkSavepointPath = new ProjectTaskFlinkSavepointPath();
            projectTaskFlinkSavepointPath.setTaskId(job.getTaskId());
            projectTaskFlinkSavepointPath.setSavepointPath(result.getSavepointPath());
            projectTaskFlinkSavepointPath.setExecutionNode(result.getExecuteIp());
            projectTaskFlinkSavepointPath.setCompanyId(job.getCompanyId());
            projectTaskFlinkSavepointPath.setOrgId(job.getOrgId());
            projectTaskFlinkSavepointPath.setAllowDelete(job.getAllowDelete());
            projectTaskFlinkSavepointPath.setAllowEdit(job.getAllowEdit());
            projectTaskFlinkSavepointPath.setAddUserId(job.getAddUserId());
            projectTaskFlinkSavepointPath.setUpdateUserId(job.getUpdateUserId());
            projectTaskFlinkSavepointPathMapper.insert(projectTaskFlinkSavepointPath);
            return;
        }

        if (TaskTypeEnum.getTaskTypeEnum(job.getAddType()) == TaskTypeEnum.WORKFLOW_TASK) {
            String executeNodeId = job.getExecuteNodeId();
            String flowRunJobId = job.getFlowRunJobId();
            
            LambdaUpdateWrapper<FlowRunJobNode> flowRunJobNodeLambdaUpdateWrapper = new LambdaUpdateWrapper<FlowRunJobNode>();
            if (ObjectUtil.isNotEmpty(result.getStartDate())) {
                flowRunJobNodeLambdaUpdateWrapper.set(FlowRunJobNode::getExecuteTime, result.getStartDate());
            }
            if (ObjectUtil.isNotEmpty(result.getEndDate())) {
                flowRunJobNodeLambdaUpdateWrapper.set(FlowRunJobNode::getCompletedTime, result.getEndDate());
            }
            if (ObjectUtil.isNotEmpty(result.getTimer())) {
                flowRunJobNodeLambdaUpdateWrapper.set(FlowRunJobNode::getUsageTime, result.getTimer());
            }
            flowRunJobNodeLambdaUpdateWrapper.set(FlowRunJobNode::getStatus, result.getStatus());
            flowRunJobNodeLambdaUpdateWrapper.eq(FlowRunJobNode::getExecuteNodeId, executeNodeId);
            flowRunJobNodeLambdaUpdateWrapper.eq(FlowRunJobNode::getFlowRunJobId, flowRunJobId);
            flowRunJobNodeMapper.update(null, flowRunJobNodeLambdaUpdateWrapper);

            flowRunJobPnodeMapper.update(null, new LambdaUpdateWrapper<FlowRunJobPnode>()
                    .eq(FlowRunJobPnode::getExecuteNodeId, executeNodeId)
                    .eq(FlowRunJobPnode::getFlowRunJobId, flowRunJobId)
                    .set(FlowRunJobPnode::getStatus, result.getStatus())
            );
        }
    }

    @Override
    public void taskPush() {
        List<String> executeNodes = Zk.getExecuteNodes();
        log.info("执行器节点:" + executeNodes);
        if (executeNodes.size() == 0) {
            log.info("执行器未启动");
            return;
        }
        int totalRun = 0;
        Map<String, Integer> executeNodeMap = new HashMap<>();
        for (String executeNode : executeNodes) {
            int runNum = CacheCore.getTaskRunnerNum(executeNode);
            totalRun += runNum;
            int freeRunNum = GlobalConstant.concurrentConsumers - runNum;
            if (freeRunNum <= 0) {
                continue;
            }
            executeNodeMap.put(executeNode, freeRunNum);
        }
        ConfVo conf = confService.getConf();
        if (ObjectUtils.isEmpty(conf)) {
            log.info("请先进行系统配置才能运行任务,路径:项目管理->系统配置");
            return;
        }
        if (ObjectUtils.isEmpty(conf.getConfStore())) {
            log.info("请配置文件存储服务,路径:项目管理->系统配置->存储配置");
            return;
        }
        IStoreClient storeClient = StorePools.getStoreClient(conf.getConfStore());
        if (ObjectUtils.isEmpty(storeClient)) {
            log.info("请配置文件存储服务,路径:项目管理->系统配置->存储配置");
            return;
        }

        int runBasicQos = GlobalConstant.concurrentConsumers * executeNodes.size();
        int limitSize = runBasicQos - totalRun;
        log.info("任务推送队列开始,执行器数量:" + executeNodes.size() + ",当前队列大小:" + runBasicQos + ",正在运行:" + totalRun + ",推送数量:" + limitSize);
        if (limitSize > 0) {
            List<TaskJobInfo> list = baseMapper.queryTaskJobInfo(limitSize);
            for (Map.Entry<String, Integer> entry : executeNodeMap.entrySet()) {
                List<TaskJobInfo> sendList = list.stream().limit(entry.getValue()).collect(Collectors.toList());
                for (TaskJobInfo taskJobInfo : sendList) {
                    try {
                        String filePath = "";
                        String bucketName = "";
                        switch (ExecuteTaskTypeEnum.getExecuteTaskType(taskJobInfo.getTaskType())) {
                            case SYNC:
                                filePath = filePath.concat("/").concat(conf.getConfDatax().getScriptPath());
                                bucketName = conf.getConfDatax().getBucketName();
                                break;
                            case SPARK_SQL:
                            case SQL:
                                filePath = filePath.concat("/").concat(conf.getConfSql().getScriptPath());
                                bucketName = conf.getConfSql().getBucketName();
                                break;
                            case FLINK_SQL:
                                filePath = filePath.concat("/").concat(conf.getConfFlink().getScriptPath());
                                bucketName = conf.getConfFlink().getBucketName();
                                break;
                            default:
                                filePath = filePath.concat("/").concat(conf.getConfGeneral().getScriptPath());
                                bucketName = conf.getConfGeneral().getBucketName();
                        }
                        taskJobInfo.setJobServer(JobUtils.createJobServer(taskJobInfo.getJobId(), conf.getConfBase().getJobService()));

                        ConfConvert.getConfVo(conf, taskJobInfo.getEvnContent(), taskJobInfo.getWorkSpaceType());
                        taskJobInfo.setWorkSpaceType(taskJobInfo.getWorkSpaceType());
                        taskJobInfo.setBase(conf.getConfBase());
                        taskJobInfo.setYarn(conf.getConfYarn());
                        taskJobInfo.setDatax(conf.getConfDatax());
                        taskJobInfo.setSql(conf.getConfSql());
                        taskJobInfo.setFlink(conf.getConfFlink());
                        taskJobInfo.setGeneral(conf.getConfGeneral());
                        taskJobInfo.setNomad(conf.getConfNomad());

                        String fileKey = filePath.concat("/")
                                .concat(taskJobInfo.getTaskId())
                                .concat("/").concat(taskJobInfo.getJobId()).concat(".txt");
                        String storeKey = storeClient.uploadContent(bucketName, fileKey, JsonKit.toJsonString(taskJobInfo), true);

                        ExecuteJob executeJob = new ExecuteJob();
                        BeanUtils.copyProperties(taskJobInfo, executeJob);
                        BeanUtils.copyProperties(conf.getConfStore(), executeJob);
                        BeanUtils.copyProperties(conf.getConfNomad(), executeJob);
                        executeJob.setStoreKey(storeKey);
                        executeJob.setBucketName(bucketName);
                        redisStreamService.send(GlobalConstant.streamRunnerkey, executeJob);

                        RunTaskJob job = new RunTaskJob();
                        job.setJobId(taskJobInfo.getJobId());
                        job.setTaskId(taskJobInfo.getTaskId());
                        job.setStoreKey(storeKey);
                        job.setBucketName(bucketName);
                        job.setStatus(TaskStatusEnum.TO_BE_EXECUTED.getStatus());
                        baseMapper.updateById(job);
                        log.info("任务推送队列成功,taskId" + job.getTaskId() + ",JobId:" + job.getJobId());
                    } catch (Exception e) {
                        log.error("任务推送队列错误," + e);
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    @Override
    public void taskAllot(String ip, int limitSize) {
        LambdaQueryWrapper<RunTaskJob> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.select(RunTaskJob::getJobId, RunTaskJob::getTaskId, RunTaskJob::getScriptContent, RunTaskJob::getHasResult);
        queryWrapper.eq(RunTaskJob::getStatus, 1);
        queryWrapper.last("limit " + limitSize);

        List<RunTaskJob> list = baseMapper.selectList(queryWrapper);
        for (RunTaskJob runTaskJob : list) {
            RunTaskJob job = new RunTaskJob();
            job.setJobId(runTaskJob.getJobId());
            job.setTaskId(runTaskJob.getTaskId());
            job.setStatus(TaskStatusEnum.TO_BE_EXECUTED.getStatus());
            job.setHasResult(runTaskJob.getHasResult());
            job.setIp(ip);
            baseMapper.updateById(job);

            String logInfo = "任务执行服务器IP:" + ip + "\n";
            logInfo += "====================================================\n";
            logInfo += "任务执行脚本\n";
            logInfo += runTaskJob.getScriptContent() + "\n";
            logInfo += "====================================================";

            RunTaskJobLog log = new RunTaskJobLog();
            log.setJobId(job.getJobId());
            log.setTaskId(job.getTaskId());
            log.setStatus(job.getStatus());
            log.setLogContent(logInfo);
            runTaskJobLogMapper.insert(log);
        }
    }
}

