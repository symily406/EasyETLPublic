package com.easy.etl.runTaskJob.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.Dict;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.easy.etl.client.nomad.Client;
import com.easy.etl.client.nomad.NomadBase;
import com.easy.etl.client.nomad.NomadClientManager;
import com.easy.etl.client.nomad.model.NomadLog;
import com.easy.etl.common.conf.Nomad;
import com.easy.etl.conf.entity.Conf;
import com.easy.etl.conf.entity.ConfBase;
import com.easy.etl.core.constant.GlobalConstant;
import com.easy.etl.core.controller.BaseController;
import com.easy.etl.core.init.Config;
import com.easy.etl.datax.report.RunnerReport;
import com.easy.etl.dbSource.service.IDbSourceService;
import com.easy.etl.dbSource.vo.DbSourceVo;
import com.easy.etl.em.TaskSchedulerEnum;
import com.easy.etl.em.TaskStatusEnum;
import com.easy.etl.em.WorkSpaceTypeEnum;
import com.easy.etl.flink.FlinkDB;
import com.easy.etl.flink.http.gateway.SqlGatewayClient;
import com.easy.etl.flink.http.model.ClusterLog;
import com.easy.etl.flink.http.model.JobExceptions;
import com.easy.etl.projectTask.entity.ProjectTask;
import com.easy.etl.projectTask.service.IProjectTaskService;
import com.easy.etl.runTaskJob.dto.RunTaskJobLogDTO;
import com.easy.etl.runTaskJob.entity.RunTaskJob;
import com.easy.etl.runTaskJob.entity.RunTaskJobLog;
import com.easy.etl.runTaskJob.model.DataTransferStats;
import com.easy.etl.runTaskJob.model.LogInfo;
import com.easy.etl.runTaskJob.service.IRunTaskJobLogService;
import com.easy.etl.runTaskJob.service.IRunTaskJobService;
import com.easy.etl.runTaskJob.vo.RunTaskJobLogVo;
import com.easy.etl.machine.model.Sys;
import com.easy.etl.rabbitmq.task.TaskJobResult;
import com.easy.run.cache.CacheManagement;
import com.spring.boot.enums.HttpEnum;
import com.spring.boot.exception.ServerException;
import com.spring.boot.exception.ServiceException;
import com.spring.boot.ext.api.ApiResult;
import com.spring.boot.ext.kit.JwtKit;
import com.spring.boot.ext.kit.jackson.JsonKit;
import com.spring.boot.ext.plugin.debug.DebugAnnotation;
import org.apache.commons.lang3.StringUtils;
import org.apache.zookeeper.Login;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.constraints.NotNull;

import java.io.IOException;
import java.util.*;

/**
 * 任务运行日志-控制器
 *
 * @author 邵勇
 * @time 2024-01-17
 */
@Validated
@RestController
@RequestMapping(value = "/admin/etl/runTaskJobLog")
public class RunTaskJobLogController extends BaseController {

    @Autowired
    private IRunTaskJobLogService runTaskJobLogService;
    @Autowired
    private IRunTaskJobService runTaskJobService;
    @Autowired
    private IDbSourceService dbSourceService;
    @Autowired
    private IProjectTaskService projectTaskService;

    @SaCheckLogin
    @DebugAnnotation(desc = "查询正在运行的JOB")
    @GetMapping(value = "/queryRunnerJob")
    public ApiResult queryRunnerJob(@NotNull(message = "任务编码不能为空") String taskId) {
        return ApiResult.ok(runTaskJobService.queryRunnerJob(taskId));
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "flink任务运行日志")
    @GetMapping(value = "/queryFlinkLogInfo")
    public ApiResult queryFlinkLogInfo(@NotNull(message = "任务编码不能为空") String jobId, String leval,String tail) throws IOException {
        RunTaskJob taskJob = runTaskJobService.getById(jobId);
        if (ObjectUtils.isEmpty(taskJob)) {
            return ApiResult.ok();
        }
        ProjectTask projectTask=projectTaskService.getById(taskJob.getTaskId());
        if (ObjectUtils.isEmpty(projectTask)) {
            return ApiResult.ok();
        }
        if(WorkSpaceTypeEnum.getWorkSpaceTypeEnum(projectTask.getWorkSpaceType())!=WorkSpaceTypeEnum.FLINK_SQL){
            return ApiResult.ok();
        }

        DbSourceVo dbSourceVo = dbSourceService.getDbSourceById(taskJob.getDbSourceId());
        if (ObjectUtils.isEmpty(dbSourceVo)) {
            return ApiResult.ok();
        }
        try {
            if (NumberUtil.parseInt(leval,1) == 1) {
                ClusterLog log = SqlGatewayClient.fetchJobManagerLog(dbSourceVo.getJobmanagerRest()).tail(NumberUtil.parseInt(tail,-1));
                return ApiResult.ok(log.getLines());
            }
            JobExceptions ex = SqlGatewayClient.fetchJobExceptions(dbSourceVo.getJobmanagerRest(), taskJob.getApplicationId());
            return ApiResult.ok(ex.getEntries());
        } catch (Exception e) {
            throw new ServiceException(HttpEnum.ERROR.getCode(), "获取日志失败");
        }
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "任务运行日志-查询运行日志")
    @GetMapping(value = "/queryJobLogInfo")
    public ApiResult<Dict> queryJobLogInfo(@NotNull(message = "任务编码不能为空") String jobId) {
        LambdaQueryWrapper<RunTaskJob> queryJob = new LambdaQueryWrapper<>();
        queryJob.select(RunTaskJob::getTaskId, RunTaskJob::getJobId, RunTaskJob::getStatus, RunTaskJob::getHasResult, RunTaskJob::getEndTime);
        queryJob.eq(RunTaskJob::getJobId, jobId);
        List<RunTaskJob> jobs = runTaskJobService.list(queryJob);
        if (ObjectUtils.isEmpty(jobs)) {
            return ApiResult.fail("任务不存在");
        }
        RunTaskJobLogDTO param = new RunTaskJobLogDTO();
        param.setJobId(jobId);
        List<RunTaskJobLogVo> list = runTaskJobLogService.queryRunTaskJobLogAll(param);
        return ApiResult.ok(new Dict().set("job", jobs.get(0)).set("logInfo", list));
    }

    @DebugAnnotation(desc = "datax日志提交")
    @PostMapping(value = "/datax/{jobId}/{token}")
    public ApiResult dataxJobLog(@RequestBody RunnerReport report, @PathVariable String jobId, @PathVariable String token) {
        if (StringUtils.isEmpty(report.getJobId())) {
            return ApiResult.ok();
        }
        if (ObjectUtils.isEmpty(report.getIsDirty())) {
            return ApiResult.ok();
        }

        runTaskJobLogService.saveOrUpdateRunTaskJobLogSync(report);

        System.out.println(JsonKit.toJsonString(report));
        return ApiResult.ok();
    }

    @PostMapping(value = "/sqlExecute/{jobId}/{token}")
    public ApiResult sqlExecute(@RequestBody String log, @PathVariable String jobId, @PathVariable String token) {
        if (StringUtils.isEmpty(token)) {
            return ApiResult.ok();
        }
        if (StringUtils.isEmpty(log)) {
            return ApiResult.ok();
        }
        if (!StringUtils.equals(token, Config.token)) {
            return ApiResult.fail("token验证失败");
        }
        if (StringUtils.indexOf(log, "jobId") == -1) {
            return ApiResult.ok();
        }
        TaskJobResult jobResult = JsonKit.parseObject(log, TaskJobResult.class);
        if (!jobResult.getJobId().equals(jobId)) {
            return ApiResult.ok();
        }
        Integer cacheResult = StringUtils.isEmpty(jobResult.getResult()) ? 0 : 1;
        LogInfo logInfo = new LogInfo();
        BeanUtils.copyProperties(jobResult, logInfo);
        logInfo.setDate(DateUtil.format(jobResult.getEndDate(), "yyyy-MM-dd HH:mm:ss"));
        runTaskJobLogService.saveOrUpdateRunTaskJobLog(logInfo, cacheResult);
        return ApiResult.ok();
    }

    @GetMapping(value = "/logs/{jobId}")
    public ApiResult logs(@PathVariable String jobId) {
        ConfBase base = CacheManagement.getConf().getConfBase();
        if (TaskSchedulerEnum.getTaskSchedulerEnum(base.getTaskSchedulerType()) == TaskSchedulerEnum.NOMAD) {
            RunTaskJob runTaskJob = runTaskJobService.getById(jobId);
            if (ObjectUtils.isEmpty(runTaskJob)) {
                throw new ServerException(HttpEnum.ERROR, "任务不存在");
            }
            Nomad nomad = CacheManagement.getConf().getConfNomad();
            Client client = NomadClientManager.getClient(nomad.getNomadAddress(), nomad.getToken(), null);
            NomadLog jobLog = client.getJobLog(jobId, nomad.getNamespace(), 0);
            return ApiResult.ok(jobLog);
        }
        return ApiResult.fail("任务不存在");
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "任务运行日志-分页查询")
    @GetMapping(value = "/queryAll")
    public ApiResult<List<RunTaskJobLogVo>> queryAll(RunTaskJobLogDTO param) {
        List<RunTaskJobLogVo> list = runTaskJobLogService.queryRunTaskJobLogAll(param);
        return ApiResult.ok(list);
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "任务运行日志-根据主键返回")
    @GetMapping(value = "/getById")
    @SaCheckPermission(value = {"admin:etl:runTaskJobLog:getById"})
    public ApiResult<RunTaskJobLog> getById(@NotNull(message = "主键不能为空") String logId) {
        return ApiResult.ok(runTaskJobLogService.getById(logId));
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "任务运行日志-根据主键删除")
    @GetMapping(value = "/deleteById")
    @SaCheckPermission(value = {"admin:etl:runTaskJobLog:deleteById"})
    public ApiResult deleteById(@NotNull(message = "主键不能为空") String logId) {
        if (getLoginUser().getIsReadOnly() != null && getLoginUser().getIsReadOnly() == 1) {
            return ApiResult.fail("当前帐号为演示帐号,不能执行删除操作!!");
        }
        runTaskJobLogService.removeById(logId);
        return ApiResult.ok();
    }

}

