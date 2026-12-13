package com.easy.etl.projectTaskEvn.controller;

import cn.dev33.satoken.annotation.SaCheckLogin;
import cn.hutool.core.lang.Dict;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.easy.etl.core.controller.BaseController;
import com.easy.etl.conf.entity.Conf;
import com.easy.etl.conf.service.IConfService;
import com.easy.etl.conf.utils.ConfConvert;
import com.easy.etl.conf.vo.ConfVo;
import com.easy.etl.em.TaskSchedulerEnum;
import com.easy.etl.projectTask.entity.ProjectTask;
import com.easy.etl.projectTask.service.IProjectTaskService;
import com.easy.etl.projectTaskEvn.entity.ProjectTaskEvn;
import com.easy.etl.projectTaskEvn.service.IProjectTaskEvnService;
import com.spring.boot.ext.api.ApiResult;
import com.spring.boot.ext.plugin.debug.DebugAnnotation;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

/**
 * 任务环境变量-控制器
 *
 * @author 邵勇
 * @time 2024-01-17
 */
@Validated
@RestController
@RequestMapping(value = "/admin/etl/projectTaskEvn")
public class ProjectTaskEvnController extends BaseController {

    @Autowired
    private IProjectTaskEvnService projectTaskEvnService;
    @Autowired
    private IProjectTaskService projectTaskService;
    @Autowired
    private IConfService confService;

    @SaCheckLogin
    @DebugAnnotation(desc = "任务环境变量-保存或修改")
    @PostMapping(value = "/saveOrUpdate")
    public ApiResult saveOrUpdate(@Validated ProjectTaskEvn projectTaskEvn, int taskStep) {
        if (getLoginUser().getIsReadOnly() != null && getLoginUser().getIsReadOnly() == 1) {
            return ApiResult.fail("当前帐号为演示帐号,不能执行保存操作!!");
        }
        ProjectTask projectTask = projectTaskService.getById(projectTaskEvn.getTaskId());
        if (projectTask == null) {
            return ApiResult.fail("任务不存在");
        }
        projectTaskEvn.setId(projectTask.getTaskId());
        if (projectTaskEvnService.saveOrUpdateProjectTaskEvn(projectTaskEvn, taskStep)) {
            return ApiResult.ok(projectTaskEvn);
        }
        return ApiResult.fail("更新失败");
    }

    @SaCheckLogin
    @DebugAnnotation(desc = "任务环境变量-根据主键返回")
    @GetMapping(value = "/getById")
    public ApiResult getById(@NotNull(message = "taskId不能为空") String taskId) {
        return ApiResult.ok(projectTaskEvnService.getProjectTaskEvns(taskId));
    }
}

