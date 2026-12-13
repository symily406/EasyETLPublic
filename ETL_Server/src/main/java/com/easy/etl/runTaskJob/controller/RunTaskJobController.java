package com.easy.etl.runTaskJob.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.IdUtil;
import cn.hutool.db.Entity;
import com.alibaba.druid.DbType;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.easy.etl.common.db.em.DbEnum;
import com.easy.etl.common.db.kit.DbKit;
import com.easy.etl.common.db.kit.HiveKit;
import com.easy.etl.common.db.model.SqlTable;
import com.easy.etl.common.exception.util.ServiceExceptionUtil;
import com.easy.etl.common.expression.kit.Expression;
import com.easy.etl.conf.service.IConfService;
import com.easy.etl.conf.vo.ConfVo;
import com.easy.etl.core.constant.GlobalConstant;
import com.easy.etl.core.controller.BaseController;
import com.easy.etl.datax.model.PreScriptContent;
import com.easy.etl.dbSource.vo.DbSourceVo;
import com.easy.etl.em.*;
import com.easy.etl.batchTask.batchProjectLayerTaskWrite.service.IBatchProjectLayerTaskWriteService;
import com.easy.etl.batchTask.batchProjectLayerTaskWrite.vo.BatchProjectLayerTaskWriteVo;
import com.easy.etl.dbSource.entity.DbSource;
import com.easy.etl.dbSource.service.IDbSourceService;
import com.easy.etl.flink.FlinkDB;
import com.easy.etl.flink.em.*;
import com.easy.etl.flink.model.sql.FlinkSQL;
import com.easy.etl.projectTask.entity.ProjectTask;
import com.easy.etl.projectTask.entity.ProjectTaskFlink;
import com.easy.etl.projectTask.entity.ProjectTaskFlinkSavepointPath;
import com.easy.etl.projectTask.entity.ProjectTaskSchedue;
import com.easy.etl.projectTask.service.IProjectTaskFlinkSavepointPathService;
import com.easy.etl.projectTask.service.IProjectTaskFlinkService;
import com.easy.etl.projectTask.service.IProjectTaskSchedueService;
import com.easy.etl.projectTask.service.IProjectTaskService;
import com.easy.etl.projectTaskEvn.entity.ProjectTaskEvn;
import com.easy.etl.projectTaskEvn.service.IProjectTaskEvnService;
import com.easy.etl.projectTaskParameter.service.IProjectTaskParameterService;
import com.easy.etl.projectTaskScript.entity.ProjectTaskScript;
import com.easy.etl.projectTaskScript.service.IProjectTaskScriptService;
import com.easy.etl.rabbitmq.task.TaskJobInfo;
import com.easy.etl.runTaskJob.dto.RunTaskJobDTO;
import com.easy.etl.runTaskJob.dto.result.JobHeader;
import com.easy.etl.runTaskJob.dto.result.JobResult;
import com.easy.etl.runTaskJob.entity.RunTaskJob;
import com.easy.etl.runTaskJob.service.IRunTaskJobService;
import com.easy.etl.runTaskJob.vo.RunTaskJobVo;
import com.easy.etl.store.IStoreClient;
import com.easy.etl.store.StorePools;
import com.easy.etl.taskJob.entity.TaskJob;
import com.easy.etl.taskJob.service.ITaskJobService;
import com.easy.etl.utils.JobUtils;
import com.spring.boot.ext.api.ApiResult;
import com.spring.boot.ext.kit.JwtKit;
import com.spring.boot.ext.kit.jackson.JsonKit;
import com.spring.boot.ext.plugin.debug.DebugAnnotation;
import com.spring.boot.ext.plugin.mybatis.page.Condition;
import com.spring.boot.ext.plugin.mybatis.page.Query;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.NotNull;

import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

import static com.easy.etl.em.ExecuteTaskTypeEnum.FLINK_SQL;

/**
 * 任务运行-控制器
 *
 * @author 邵勇
 * @time 2024-01-17
 */
@Validated
@RestController
@RequestMapping(value = "/admin/etl/runTaskJob")
public class RunTaskJobController extends BaseController {

    @Autowired
    private IRunTaskJobService runTaskJobService;
    @Autowired
    private IProjectTaskService projectTaskService;
    @Autowired
    private IDbSourceService dbSourceService;

    @Autowired
    private IProjectTaskParameterService projectTaskParameterService;
    @Autowired
    private IProjectTaskEvnService projectTaskEvnService;

    @Autowired
    private IBatchProjectLayerTaskWriteService batchProjectLayerTaskWriteService;

    @Autowired
    private IConfService confService;
    @Autowired
    private IProjectTaskFlinkService projectTaskFlinkService;

    @Autowired
    private ITaskJobService taskJobService;

    @Autowired
    private IProjectTaskSchedueService projectTaskSchedueService;

    @Autowired
    private IProjectTaskFlinkSavepointPathService projectTaskFlinkSavepointPathService;

    @Autowired
    private IProjectTaskScriptService projectTaskScriptService;

    @DebugAnnotation(desc = "获取任务脚本")
    @GetMapping(value = "/getScriptContent/{jobId}/{token}")
    public String jobStop(@NotNull(message = "任务id不能为空") @PathVariable String jobId, @NotNull(message = "令牌不能为空") @PathVariable String token) {

        RunTaskJob runnerJob = runTaskJobService.getById(jobId);
        if (ObjectUtils.isEmpty(runnerJob)) {
            throw ServiceExceptionUtil.exception("任务不存在");
        }
        String scriptContent = "";
        switch (WorkSpaceTypeEnum.getWorkSpaceTypeEnum(Integer.parseInt(runnerJob.getWorkSpaceType()))) {
            case SYNC:
                ConfVo conf = confService.getConf();
                scriptContent = StringUtils.replace(runnerJob.getScriptContent(),
                        GlobalConstant.dataxServerExpression, JobUtils.createJobServer(runnerJob.getJobId(), conf.getConfBase().getDataxLogService()));
                break;
            case SQL:
            case SPARK_SQL:
                try {
                    DbSourceVo dbSourceVo = dbSourceService.getDbSourceById(runnerJob.getDbSourceId());
                    DbEnum dbType = DbEnum.getBySourceTypeCode(dbSourceVo.getSourceTypeCode());
                    List<String> sqls = DbKit.parseSql(DbKit.removeComments(runnerJob.getScriptContent()), dbType.getDbType());
                    TaskJobInfo taskJobInfo = new TaskJobInfo();
                    taskJobInfo.setJdbcDrive(dbSourceVo.getJdbcDrive());
                    taskJobInfo.setJdbcUrl(dbSourceVo.getJdbcUrl());
                    taskJobInfo.setUserName(dbSourceVo.getUserName());
                    taskJobInfo.setPassword(dbSourceVo.getPassword());
                    taskJobInfo.setSqls(sqls);
                    taskJobInfo.setHasResult(runnerJob.getHasResult());
                    taskJobInfo.setSourceTypeCode(dbSourceVo.getSourceTypeCode());
                    scriptContent = JsonKit.toJsonString(taskJobInfo);
                } catch (Exception e) {
                    throw ServiceExceptionUtil.exception("sql解析错误");
                }
                break;
            case FLINK_SQL:
                try {
                    DbSourceVo dbSourceVo = dbSourceService.getDbSourceById(runnerJob.getDbSourceId());
                    List<String> sqls = JsonKit.parseList(runnerJob.getScriptContent(), String.class);
                    TaskJobInfo taskJobInfo = new TaskJobInfo();
                    taskJobInfo.setJdbcDrive(dbSourceVo.getJdbcDrive());
                    taskJobInfo.setJdbcUrl(dbSourceVo.getJdbcUrl());
                    taskJobInfo.setUserName(dbSourceVo.getUserName());
                    taskJobInfo.setPassword(dbSourceVo.getPassword());
                    taskJobInfo.setSqls(sqls);
                    taskJobInfo.setHasResult(runnerJob.getHasResult());
                    taskJobInfo.setSourceTypeCode(dbSourceVo.getSourceTypeCode());
                    scriptContent = JsonKit.toJsonString(taskJobInfo);
                } catch (Exception e) {
                    throw ServiceExceptionUtil.exception("sql解析错误");
                }
                break;
            case  DB_METADATA:
            case ICEBERG_MAINTENANC:
                scriptContent = runnerJob.getScriptContent();
                break;
        }
        return scriptContent;
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "任务停止")
    @GetMapping(value = "/jobStop")
    public ApiResult jobStop(@NotNull(message = "主键不能为空") String jobId) {
        runTaskJobService.jobStop(Arrays.asList(jobId));
        return ApiResult.ok("任务停止成功");
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "任务运行-保存或修改")
    @PostMapping(value = "/saveOrUpdate")
    public ApiResult saveOrUpdate(@Validated RunTaskJob runTaskJob) throws SQLException {
        if (getLoginUser().getIsReadOnly() != null && getLoginUser().getIsReadOnly() == 1) {
            return ApiResult.fail("当前帐号为演示帐号,不能执行保存操作!!");
        }
        RunTaskJob runnerJob = runTaskJobService.queryRunnerJob(runTaskJob.getTaskId());
        if (!ObjectUtils.isEmpty(runnerJob)) {
            return ApiResult.ok(new Dict().set("jobId", runnerJob.getJobId()).set("isOldRunner", true));
        }

        ProjectTask projectTask = projectTaskService.getById(runTaskJob.getTaskId());
        if (projectTask == null) {
            return ApiResult.fail("任务不存在");
        }
        ConfVo conf = confService.getConf();
        if (ObjectUtils.isEmpty(conf)) {
            return ApiResult.fail("请先进行系统配置才能运行任务,路径:项目管理->系统配置");
        }
        if (ObjectUtils.isEmpty(conf.getConfStore())) {
            return ApiResult.fail("请配置文件存储服务,路径:项目管理->系统配置->存储配置");
        }
        IStoreClient storeClient = StorePools.getStoreClient(conf.getConfStore());
        if (ObjectUtils.isEmpty(storeClient)) {
            return ApiResult.fail("请配置文件存储服务,路径:项目管理->系统配置->存储配置");
        }

        runTaskJob.setJobId(IdUtil.getSnowflakeNextIdStr());
        Map<String, String> parameters = projectTaskParameterService.parameters(projectTask.getTaskId());
        boolean hasResult = false;
        String scriptContent = "";
        switch (WorkSpaceTypeEnum.getWorkSpaceTypeEnum(Integer.parseInt(projectTask.getWorkSpaceType()))) {
            case SYNC:
                scriptContent = Expression.parse(projectTaskService.createDataxJson(projectTask.getTaskId(), 1, 1), parameters);
                runTaskJob.setScriptContent(scriptContent);
                BatchProjectLayerTaskWriteVo write = batchProjectLayerTaskWriteService.queryBatchProjectLayerTaskWrite(projectTask.getTaskId());
                if (!ObjectUtils.isEmpty(write) && StringUtils.isNotBlank(write.getPt())) {
                    PreScriptContent preScriptContent = new PreScriptContent();
                    preScriptContent.setDbSourceId(write.getDbSourceId());
                    preScriptContent.setJdbcUrl(write.getJdbcUrl());
                    preScriptContent.setJdbcDrive(write.getJdbcDrive());
                    preScriptContent.setUserName(write.getUserName());
                    preScriptContent.setPassword(write.getPassword());
                    preScriptContent.setScript(Expression.parse(HiveKit.createPtSql(write.getDbCatalog(), write.getDbSchema(), write.getTableName(), write.getPt()), parameters));
                    runTaskJob.setPreScriptContent(JsonKit.toJsonString(preScriptContent));
                }
                break;
            case SPARK_SQL:
            case SQL:
                DbSourceVo dbSource = dbSourceService.getDbSourceById(runTaskJob.getDbSourceId());
                if (ObjectUtils.isEmpty(dbSource)) {
                    throw ServiceExceptionUtil.exception("数据源错误");
                }
                scriptContent = Expression.parse(runTaskJob.getScriptContent(), parameters);
                SqlTable sqlTable = DbKit.parseSqlTables(DbKit.removeComments(scriptContent), dbSource.getSourceTypeCode());
                if (!sqlTable.isSucced()) {
                    return ApiResult.fail(sqlTable.getMessage());
                }
                hasResult = DbKit.sqlHasResult(sqlTable.getTables());
                runTaskJob.setScriptContent(scriptContent);
                break;
            case FLINK_SQL:
                if (TaskSubmitEnum.getTaskSubmitEnum(projectTask.getIsSubmit()) == TaskSubmitEnum.NO_SUBMIT) {
                    throw ServiceExceptionUtil.exception("任务未提交，不能运行");
                }
                ProjectTaskScript projectTaskScript = projectTaskScriptService.getById(projectTask.getTaskId());
                if (projectTaskScript == null) {
                    throw ServiceExceptionUtil.exception("任务未提交，不能运行");
                }
                String runScript = Expression.parse(projectTaskScript.getScriptContent(), parameters);
                runTaskJob.setScriptContent(Expression.dynamicExpression(runScript,  DateFormatUtils.format(new Date(), "yyyy-MM-dd HH:mm:ss")));
                scriptContent = Expression.parse(runTaskJob.getScriptContent(), parameters);
                List<FlinkSQL> sqls = FlinkDB.parseFlinkSql(scriptContent);
                if (ObjectUtils.isEmpty(sqls)) {
                    throw ServiceExceptionUtil.exception("Flink SQL语句解析错误");
                }
                List<FlinkSQL> sqlSet = sqls.stream().filter(v -> v.getFlinkSqlEnum() == FlinkSqlEnum.SET).collect(Collectors.toList());
                sqlSet.removeIf(v -> {
                    if (FlinkConfigOptionEnum.fromKey(v.getSetKey()) == FlinkConfigOptionEnum.PIPELINE_NAME
                            || FlinkConfigOptionEnum.fromKey(v.getSetKey()) == FlinkConfigOptionEnum.PARALLELISM_DEFAULT
                            || FlinkConfigOptionEnum.fromKey(v.getSetKey()) == FlinkConfigOptionEnum.EXECUTION_SAVEPOINT_PATH
                    ) {
                        return true;
                    }
                    return false;
                });
                List<String> finalSqls = new ArrayList<>();
                ProjectTaskFlink projectTaskFlink = projectTaskFlinkService.getById(projectTask.getTaskId());
                FlinkSavepointTacticsEnum flinkSavepointTacticsEnum = FlinkSavepointTacticsEnum.getFlinkSavepointTacticsEnum(projectTaskFlink.getSavepointStrategy());
                boolean EXECUTION_SAVEPOINT_PATH = false;
                String savepointPath = null;
                if (!ObjectUtils.isEmpty(projectTaskFlink)
                        && FlinkMethodEnum.getFlinkMethodEnum(projectTaskFlink.getExecutionMethod()) == FlinkMethodEnum.STREAMING
                        && flinkSavepointTacticsEnum != FlinkSavepointTacticsEnum.DISABLED
                ) {
                    List<ProjectTaskFlinkSavepointPath> savepointPaths = projectTaskFlinkSavepointPathService.savepointPaths(projectTask.getTaskId());
                    switch (flinkSavepointTacticsEnum) {
                        case LATEST:
                            if (!ObjectUtils.isEmpty(savepointPaths)) {
                                savepointPath = savepointPaths.get(0).getSavepointPath();
                            }
                            break;
                        case EARLIEST:
                            if (!ObjectUtils.isEmpty(savepointPaths)) {
                                savepointPath = savepointPaths.get(savepointPaths.size() - 1).getSavepointPath();
                            }
                            break;
                        case SPECIFIED:
                            if (!StringUtils.isEmpty(projectTaskFlink.getSavepointPath())) {
                                ProjectTaskFlinkSavepointPath path = savepointPaths.stream().filter(v -> v.getSavepointPathId().equals(projectTaskFlink.getSavepointPath())).findFirst().orElse(new ProjectTaskFlinkSavepointPath());
                                savepointPath = path.getSavepointPath();
                            }
                            break;
                    }
                }
                if (StringUtils.isNotBlank(savepointPath) && storeClient.savepointExists(savepointPath)) {
                    finalSqls.add("SET '" + FlinkConfigOptionEnum.EXECUTION_SAVEPOINT_PATH.getKey() + "'='" + savepointPath + "';");
                    EXECUTION_SAVEPOINT_PATH = true;
                }
                finalSqls.add("SET '" + FlinkConfigOptionEnum.PIPELINE_NAME.getKey() + "'='" + runTaskJob.getJobId() + "';");
                finalSqls.add("SET '" + FlinkConfigOptionEnum.EXECUTION_RUNTIME_MODE.getKey() + "'='" + FlinkMethodEnum.getFlinkMethodEnum(projectTaskFlink.getExecutionMethod()).getKey() + "';");
                finalSqls.add("SET '" + FlinkConfigOptionEnum.PARALLELISM_DEFAULT.getKey() + "'='" + projectTaskFlink.getParallelism() + "';");
                for (FlinkSQL sql : sqlSet) {
                    finalSqls.add(sql.getSql().concat(";"));
                }
                List<FlinkSQL> sqlNormal = sqls.stream().filter(v -> v.getFlinkSqlEnum() == FlinkSqlEnum.NORMAL).collect(Collectors.toList());
                for (FlinkSQL sql : sqlNormal) {
                    finalSqls.add(sql.getSql().concat(";"));
                }
                if (EXECUTION_SAVEPOINT_PATH) {
                    finalSqls.add("RESET '" + FlinkConfigOptionEnum.EXECUTION_SAVEPOINT_PATH.getKey() + "';");
                }
                runTaskJob.setScriptContent(JsonKit.toJsonString(finalSqls));
                if (FlinkDB.containsStatementSet(finalSqls)) {
                    runTaskJob.setScriptContent(JsonKit.toJsonString(Arrays.asList(FlinkDB.buildSqlSafely(finalSqls))));
                }
                break;
        }
        ProjectTaskEvn projectTaskEvn = projectTaskEvnService.getCurrentProjectTaskEvn(projectTask.getTaskId());
        if (!ObjectUtils.isEmpty(projectTaskEvn)) {
            runTaskJob.setEvnContent(projectTaskEvn.getEvnContent());
        }
        runTaskJob.setProjectId(projectTask.getProjectId());
        runTaskJob.setTaskId(projectTask.getTaskId());
        runTaskJob.setProjectWorkSpaceLayerRelId(projectTask.getProjectWorkSpaceLayerRelId());
        runTaskJob.setProjectWorkSpaceId(projectTask.getProjectWorkSpaceId());
        runTaskJob.setWorkSpaceType(projectTask.getWorkSpaceType());
        runTaskJob.setTaskFolderId(projectTask.getTaskFolderId());

        runTaskJob.setAddType(TaskAddTypeEnum.ADD_TYPE_1.getType());
        runTaskJob.setStatus(TaskStatusEnum.TO_BE_ALLOCATED.getStatus());
        runTaskJob.setIsRetry(0);
        runTaskJob.setRunNum(0);
        runTaskJob.setNextRunTime(new Date());
        runTaskJob.setCompanyId(projectTask.getCompanyId());
        runTaskJob.setOrgId(projectTask.getOrgId());
        runTaskJob.setHasResult(hasResult == true ? TaskResultEnum.HAS_RESULT.getStatus() : TaskResultEnum.NO_RESULT.getStatus());

        if (runTaskJobService.saveOrUpdateRunTaskJob(runTaskJob)) {
            return ApiResult.ok(new Dict().set("jobId", runTaskJob.getJobId()).set("isOldRunner", false));
        }
        return ApiResult.fail("添加运行任务失败");
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "任务运行-分页查询")
    @GetMapping(value = "/queryPage")
    public ApiResult<IPage<RunTaskJobVo>> queryPage(Query query, RunTaskJobDTO param) {
        String orderType = "DESC";
        if (StringUtils.isNotBlank(param.getOrderType())) {
            switch (param.getOrderType()) {
                case "ascending":
                    orderType = "ASC";
                    break;
                case "descending":
                    orderType = "DESC";
                    break;
            }
        }
        param.setOrderType(orderType);
        String orderColumn = "D.ADD_TIME";

        if (StringUtils.isNotBlank(param.getOrderColumn())) {
            switch (param.getOrderColumn()) {

                case "cornStatusDesc":
                    orderColumn = "D.CORN_STATUS";
                    break;
                case "corn":
                    orderColumn = "D.CORN";
                    break;
                case "workSpaceTypeDesc":
                    orderColumn = "D1.VALUE";
                    break;
                case "addTime":
                    orderColumn = "D.ADD_TIME";
                    break;
                case "statusDesc":
                    orderColumn = "D.STATUS";
                    break;
                case "usageTime":
                    orderColumn = "D.USAGE_TIME";
                    break;
                case "startTime":
                    orderColumn = "D.START_TIME";
                    break;
                case "endTime":
                    orderColumn = "D.END_TIME";
                    break;
                case "readRecords":
                    orderColumn = "D.READ_RECORDS";
                    break;
                case "readWriteFailures":
                    orderColumn = "D.READ_WRITE_FAILURES";
                    break;
            }
        }

        List<String> orderColumns = Arrays.asList(StringUtils.split(orderColumn, ","));
        StringBuilder orderBy = new StringBuilder();
        for (String column : orderColumns) {
            if (StringUtils.isNotBlank(orderBy)) {
                orderBy.append(",");
            }
            orderBy.append(column).append(" ").append(param.getOrderType());
        }
        param.setOrderBy(orderBy.toString());

        page = runTaskJobService.queryRunTaskJobPage(Condition.getPage(query), param);
        return ApiResult.ok(page);
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "任务运行-根据主键返回")
    @GetMapping(value = "/getById")
    public ApiResult<RunTaskJob> getById(@NotNull(message = "主键不能为空") String jobId) {
        return ApiResult.ok(runTaskJobService.getById(jobId));
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "任务运行-根据主键删除")
    @GetMapping(value = "/deleteById")
    public ApiResult deleteById(@NotNull(message = "主键不能为空") String jobId) {
        if (getLoginUser().getIsReadOnly() != null && getLoginUser().getIsReadOnly() == 1) {
            return ApiResult.fail("当前帐号为演示帐号,不能执行删除操作!!");
        }
        runTaskJobService.removeById(jobId);
        return ApiResult.ok();
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "返回任务结果")
    @GetMapping(value = "/removeTaskJobResult")
    public ApiResult removeTaskJobResult(@NotNull(message = "任务ID不能为空") String taskId, @NotNull(message = "任务ID不能为空") String jobId) {
        if (getLoginUser().getIsReadOnly() != null && getLoginUser().getIsReadOnly() == 1) {
            return ApiResult.fail("当前帐号为演示帐号,不能执行删除操作!!");
        }
        return ApiResult.ok(runTaskJobService.removeTaskJobResult(jobId, taskId));
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "返回任务结果")
    @GetMapping(value = "/queryTaskJobByTaskId")
    public ApiResult queryTaskJobByTaskId(@NotNull(message = "任务ID不能为空") String taskId) {
        return ApiResult.ok(runTaskJobService.queryTaskJobByTaskId(taskId));
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "返回任务结果")
    @GetMapping(value = "/queryJobResult")
    public ApiResult queryJobResult(@NotNull(message = "任务ID不能为空") String jobId) {
        String result = runTaskJobService.queryJobResult(jobId);
        RunTaskJob runTaskJob = runTaskJobService.getById(jobId);
        if (ObjectUtils.isEmpty(runTaskJob)) {
            return ApiResult.ok(20000, "无结果", null);
        }
        String runSql = DbKit.removeComments(runTaskJob.getScriptContent());
        if (StringUtils.isNotEmpty(result)) {
            List<Entity> list = JsonKit.parseList(result, Entity.class);
            if (ObjectUtils.isEmpty(list)) {
                return ApiResult.ok(new JobResult(runSql, runTaskJob.getUsageTime()));
            }
            Entity entity = list.get(0);
            List<JobHeader> headers = new ArrayList<>();
            for (Map.Entry<String, Object> entry : entity.entrySet()) {
                headers.add(new JobHeader(entry.getKey(), entry.getKey(), "180"));
            }
            return ApiResult.ok(new JobResult(list, headers, runSql, runTaskJob.getUsageTime()));
        }
        return ApiResult.ok(new JobResult(runSql, runTaskJob.getUsageTime()));
    }
}

